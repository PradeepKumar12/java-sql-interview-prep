package java8.withoutstream.advanced;

import java.io.IOException;
import java.util.concurrent.Callable;

/**
 * Problem: Run a callback with two acquired resources and preserve cleanup failures.
 * Approach: Use nested try-with-resources so Java closes resources in reverse order
 * and automatically adds close failures as suppressed exceptions.
 * Time: O(1) orchestration. Space: O(1) auxiliary orchestration space.
 */
public class P219_ResourceFailurePropagation {
    public static class JobExecutionException extends Exception {
        private static final long serialVersionUID = 1L;

        public JobExecutionException(Throwable cause) {
            super("Resource job failed", cause);
        }
    }

    public interface ResourceCallback {
        void execute(AutoCloseable first, AutoCloseable second) throws Exception;
    }

    public interface JobCallback extends ResourceCallback {
    }

    public static class ResourceExecutor {
        public static void execute(
                Callable<? extends AutoCloseable> firstAcquisition,
                Callable<? extends AutoCloseable> secondAcquisition,
                ResourceCallback callback) throws JobExecutionException {
            P219_ResourceFailurePropagation.execute(
                    firstAcquisition, secondAcquisition, callback);
        }
    }

    public static void execute(
            Callable<? extends AutoCloseable> firstAcquisition,
            Callable<? extends AutoCloseable> secondAcquisition,
            ResourceCallback callback) throws JobExecutionException {
        if (firstAcquisition == null) {
            throw new IllegalArgumentException("firstAcquisition must not be null");
        }
        if (secondAcquisition == null) {
            throw new IllegalArgumentException("secondAcquisition must not be null");
        }
        if (callback == null) {
            throw new IllegalArgumentException("callback must not be null");
        }

        try {
            // Acquiring the second resource is nested, so successful/failed acquisition
            // always gives try-with-resources a chance to close the first resource.
            try (AutoCloseable first = firstAcquisition.call()) {
                if (first == null) {
                    throw new IllegalArgumentException("first resource must not be null");
                }
                try (AutoCloseable second = secondAcquisition.call()) {
                    if (second == null) {
                        throw new IllegalArgumentException("second resource must not be null");
                    }
                    callback.execute(first, second);
                }
            }
        } catch (Error error) {
            throw error;
        } catch (Exception exception) {
            throw new JobExecutionException(exception);
        }
    }

    private static final class ClosingResource implements AutoCloseable {
        private final String name;
        private final String closeFailure;

        ClosingResource(String name, String closeFailure) {
            this.name = name;
            this.closeFailure = closeFailure;
        }

        @Override
        public void close() throws Exception {
            if (closeFailure != null) {
                throw new IOException(closeFailure);
            }
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public static void main(String[] args) throws Exception {
        execute(
                new Callable<AutoCloseable>() {
                    @Override
                    public AutoCloseable call() {
                        return new ClosingResource("first", null);
                    }
                },
                new Callable<AutoCloseable>() {
                    @Override
                    public AutoCloseable call() {
                        return new ClosingResource("second", null);
                    }
                },
                new ResourceCallback() {
                    @Override
                    public void execute(AutoCloseable first, AutoCloseable second) {
                        System.out.println("Execution: " + first + "," + second);
                    }
                });
        System.out.println("Success and cleanup: PASSED");

        try {
            execute(
                    new Callable<AutoCloseable>() {
                        @Override
                        public AutoCloseable call() {
                            return new ClosingResource("first", "close-first");
                        }
                    },
                    new Callable<AutoCloseable>() {
                        @Override
                        public AutoCloseable call() {
                            return new ClosingResource("second", "close-second");
                        }
                    },
                    new ResourceCallback() {
                        @Override
                        public void execute(AutoCloseable first, AutoCloseable second)
                                throws Exception {
                            throw new IOException("work");
                        }
                    });
            throw new AssertionError("Callback failure must not report success");
        } catch (JobExecutionException exception) {
            Throwable cause = exception.getCause();
            Throwable[] suppressed = cause.getSuppressed();
            if (!"work".equals(cause.getMessage()) ||
                    suppressed.length != 2 ||
                    !"close-second".equals(suppressed[0].getMessage()) ||
                    !"close-first".equals(suppressed[1].getMessage())) {
                throw new AssertionError("Incorrect callback/close failure propagation");
            }
            System.out.println("Callback and close failures: PASSED");
            System.out.println("  cause=" + cause.getMessage());
            System.out.println("  suppressed=" + suppressed[0].getMessage() +
                    "," + suppressed[1].getMessage());
        }

        try {
            execute(
                    new Callable<AutoCloseable>() {
                        @Override
                        public AutoCloseable call() {
                            return new ClosingResource("first", "close-first");
                        }
                    },
                    new Callable<AutoCloseable>() {
                        @Override
                        public AutoCloseable call() {
                            return new ClosingResource("second", "close-second");
                        }
                    },
                    new ResourceCallback() {
                        @Override
                        public void execute(AutoCloseable first, AutoCloseable second) {
                        }
                    });
            throw new AssertionError("Close failure must not report success");
        } catch (JobExecutionException exception) {
            Throwable cause = exception.getCause();
            Throwable[] suppressed = cause.getSuppressed();
            if (!"close-second".equals(cause.getMessage()) ||
                    suppressed.length != 1 ||
                    !"close-first".equals(suppressed[0].getMessage())) {
                throw new AssertionError("Incorrect close-only failure propagation");
            }
            System.out.println("Close-only failures: PASSED");
        }

        try {
            execute(
                    new Callable<AutoCloseable>() {
                        @Override
                        public AutoCloseable call() {
                            return new ClosingResource("first", null);
                        }
                    },
                    new Callable<AutoCloseable>() {
                        @Override
                        public AutoCloseable call() throws Exception {
                            throw new IOException("second-acquisition");
                        }
                    },
                    new ResourceCallback() {
                        @Override
                        public void execute(AutoCloseable first, AutoCloseable second) {
                        }
                    });
            throw new AssertionError("Second acquisition failure must not report success");
        } catch (JobExecutionException exception) {
            if (!"second-acquisition".equals(exception.getCause().getMessage())) {
                throw new AssertionError("Second acquisition failure lost");
            }
            System.out.println("Second acquisition failure with first cleanup: PASSED");
        }

        try {
            execute(
                    new Callable<AutoCloseable>() {
                        @Override
                        public AutoCloseable call() throws Exception {
                            throw new IOException("first-acquisition");
                        }
                    },
                    new Callable<AutoCloseable>() {
                        @Override
                        public AutoCloseable call() {
                            throw new AssertionError("Second acquisition must not run");
                        }
                    },
                    new ResourceCallback() {
                        @Override
                        public void execute(AutoCloseable first, AutoCloseable second) {
                        }
                    });
            throw new AssertionError("First acquisition failure must not report success");
        } catch (JobExecutionException exception) {
            if (!"first-acquisition".equals(exception.getCause().getMessage())) {
                throw new AssertionError("First acquisition failure lost");
            }
            System.out.println("First acquisition failure: PASSED");
        }
    }
}
