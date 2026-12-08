package java8.datetimeapi;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.zone.ZoneRules;
import java.util.List;
import java.util.Optional;

/*
 * Problem: Convert a local date-time between IANA time zones.
 * Approach: Resolve wall time using zone rules, then convert the same Instant.
 * Time: O(1) per conversion. Space: O(1) auxiliary space.
 */
public final class P132_ZonedTimeConversion {
    private P132_ZonedTimeConversion() {
    }

    public static void main(String[] args) {
        ZoneId newYork = ZoneId.of("America/New_York");
        ZoneId kolkata = ZoneId.of("Asia/Kolkata");
        LocalDateTime sourceWallTime = LocalDateTime.of(2024, 11, 3, 9, 30);
        Optional<ZonedDateTime> source = resolveWallTime(sourceWallTime, newYork, null);

        if (source.isPresent()) {
            Instant instant = source.get().toInstant();
            ZonedDateTime destination = instant.atZone(kolkata);
            System.out.println("New York wall time: " + source.get());
            System.out.println("Same instant in UTC: " + instant);
            System.out.println("Same instant in Kolkata: " + destination);
        }

        LocalDateTime skippedSpringTime = LocalDateTime.of(2024, 3, 10, 2, 30);
        System.out.println("New York spring gap 2024-03-10T02:30: "
                + (!resolveWallTime(skippedSpringTime, newYork, null).isPresent()
                ? "rejected (no valid offset)" : "unexpectedly accepted"));

        LocalDateTime repeatedFallTime = LocalDateTime.of(2024, 11, 3, 1, 30);
        System.out.println("New York fall overlap, earlier offset: "
                + format(resolveWallTime(repeatedFallTime, newYork, ZoneOffset.ofHours(-4))));
        System.out.println("New York fall overlap, later offset: "
                + format(resolveWallTime(repeatedFallTime, newYork, ZoneOffset.ofHours(-5))));
    }

    private static String format(Optional<ZonedDateTime> value) {
        return value.isPresent() ? value.get().toString() : "unavailable";
    }

    /*
     * A gap is rejected. An overlap requires the caller to choose one of the
     * valid offsets, avoiding an implicit policy for repeated wall-clock times.
     */
    private static Optional<ZonedDateTime> resolveWallTime(LocalDateTime localDateTime, ZoneId zone,
                                                            ZoneOffset preferredOffset) {
        if (localDateTime == null || zone == null) {
            return Optional.empty();
        }
        ZoneRules rules = zone.getRules();
        List<ZoneOffset> validOffsets = rules.getValidOffsets(localDateTime);
        if (validOffsets.isEmpty()) {
            return Optional.empty();
        }
        if (preferredOffset == null) {
            return validOffsets.size() == 1
                    ? Optional.of(ZonedDateTime.ofLocal(localDateTime, zone, validOffsets.get(0)))
                    : Optional.<ZonedDateTime>empty();
        }
        if (!validOffsets.contains(preferredOffset)) {
            return Optional.empty();
        }
        return Optional.of(ZonedDateTime.ofLocal(localDateTime, zone, preferredOffset));
    }
}
