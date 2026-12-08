package java8.corejava;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/*
 * Problem: Lazily publish one validated immutable static configuration snapshot.
 * Approach: Validate and copy into a local candidate, then publish it once under synchronization.
 * Time: O(n) for one validation/copy; O(1) average for subsequent access.
 * Space: O(n) for the immutable configuration.
 */
public class P029_ValidatedStaticConfiguration {
    public static final class Configuration {
        private final int timeoutSeconds;
        private final String serviceRegion;
        private final Map<String, String> settings;

        private Configuration(int timeoutSeconds, String serviceRegion, Map<String, String> settings) {
            this.timeoutSeconds = timeoutSeconds;
            this.serviceRegion = serviceRegion;
            this.settings = Collections.unmodifiableMap(new HashMap<String, String>(settings));
        }

        public int getTimeoutSeconds() {
            return timeoutSeconds;
        }

        public String getServiceRegion() {
            return serviceRegion;
        }

        public Map<String, String> getSettings() {
            return settings;
        }
    }

    private static volatile Configuration configuration;

    private P029_ValidatedStaticConfiguration() {
    }

    /**
     * Initializes on first access. Failed validation leaves the registry uninitialized.
     * Later calls return the original snapshot, regardless of the supplied map.
     */
    public static Configuration getConfiguration(Map<String, String> suppliedSettings) {
        Configuration snapshot = configuration;
        if (snapshot != null) {
            return snapshot;
        }
        synchronized (P029_ValidatedStaticConfiguration.class) {
            snapshot = configuration;
            if (snapshot == null) {
                Configuration candidate = validateAndCopy(suppliedSettings);
                configuration = candidate;
                snapshot = candidate;
            }
        }
        return snapshot;
    }

    public static Optional<Configuration> currentConfiguration() {
        return Optional.ofNullable(configuration);
    }

    private static Configuration validateAndCopy(Map<String, String> suppliedSettings) {
        if (suppliedSettings == null) {
            throw new IllegalArgumentException("Settings must not be null");
        }
        Map<String, String> normalized = new HashMap<String, String>();
        for (Map.Entry<String, String> entry : suppliedSettings.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (key == null || value == null) {
                throw new IllegalArgumentException("Setting names and values must not be null");
            }
            String normalizedKey = key.trim();
            if (!"timeout.seconds".equals(normalizedKey)
                    && !"service.region".equals(normalizedKey)) {
                throw new IllegalArgumentException("Unknown setting: " + key);
            }
            if (normalized.containsKey(normalizedKey)) {
                throw new IllegalArgumentException("Duplicate normalized setting: " + normalizedKey);
            }
            String normalizedValue = value.trim();
            if (normalizedValue.isEmpty()) {
                throw new IllegalArgumentException("Setting value must not be blank: " + normalizedKey);
            }
            normalized.put(normalizedKey, normalizedValue);
        }

        String timeoutValue = normalized.get("timeout.seconds");
        String regionValue = normalized.get("service.region");
        if (timeoutValue == null || regionValue == null) {
            throw new IllegalArgumentException("Both timeout.seconds and service.region are required");
        }

        final int timeoutSeconds;
        try {
            timeoutSeconds = Integer.parseInt(timeoutValue);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("timeout.seconds must be an integer", exception);
        }
        if (timeoutSeconds < 1 || timeoutSeconds > 300) {
            throw new IllegalArgumentException("timeout.seconds must be between 1 and 300");
        }

        String serviceRegion = regionValue.toUpperCase(Locale.ROOT);
        normalized.put("timeout.seconds", Integer.toString(timeoutSeconds));
        normalized.put("service.region", serviceRegion);
        return new Configuration(timeoutSeconds, serviceRegion, normalized);
    }

    private static Map<String, String> settings(String timeout, String region) {
        Map<String, String> settings = new HashMap<String, String>();
        settings.put("timeout.seconds", timeout);
        settings.put("service.region", region);
        return settings;
    }

    private static void expectInvalid(Map<String, String> settings) {
        try {
            getConfiguration(settings);
            throw new AssertionError("Expected invalid configuration");
        } catch (IllegalArgumentException expected) {
            if (currentConfiguration().isPresent()) {
                throw new AssertionError("Invalid input partially initialized the registry");
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        if (currentConfiguration().isPresent()) {
            throw new AssertionError("Registry should be lazy before first access");
        }
        expectInvalid(null);
        expectInvalid(settings("30", null));
        expectInvalid(settings(" ", "APAC"));
        expectInvalid(settings("0", "APAC"));
        expectInvalid(settings("301", "APAC"));
        expectInvalid(settings("not-a-number", "APAC"));
        Map<String, String> unknown = settings("30", "APAC");
        unknown.put("service.name", "orders");
        expectInvalid(unknown);
        Map<String, String> duplicateNormalized = settings("30", "APAC");
        duplicateNormalized.put(" timeout.seconds ", "40");
        expectInvalid(duplicateNormalized);

        final Map<String, String> input = settings("30", " apac ");
        final Configuration[] results = new Configuration[8];
        Thread[] threads = new Thread[results.length];
        for (int i = 0; i < threads.length; i++) {
            final int index = i;
            threads[i] = new Thread(new Runnable() {
                @Override
                public void run() {
                    results[index] = getConfiguration(input);
                }
            });
            threads[i].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        Configuration first = results[0];
        for (Configuration result : results) {
            if (result != first) {
                throw new AssertionError("Concurrent first access must publish one shared snapshot");
            }
        }

        input.put("timeout.seconds", "90");
        Configuration later = getConfiguration(settings("45", "EMEA"));
        if (later != first || later.getTimeoutSeconds() != 30
                || !"APAC".equals(later.getServiceRegion())
                || !"30".equals(later.getSettings().get("timeout.seconds"))) {
            throw new AssertionError("Published configuration changed after initialization");
        }
        try {
            later.getSettings().put("timeout.seconds", "5");
            throw new AssertionError("Configuration settings must be read-only");
        } catch (UnsupportedOperationException expected) {
            // Exposed settings cannot mutate the published snapshot.
        }
        System.out.println("Configuration: timeout.seconds=" + later.getTimeoutSeconds()
                + ", service.region=" + later.getServiceRegion());
        System.out.println("Lazy publication, validation failures, immutable snapshot, repeated access, and concurrent access passed");
    }
}
