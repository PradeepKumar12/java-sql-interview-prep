package java8.withoutstream.advanced;

import java.math.BigDecimal;
import java.math.MathContext;

/*
 * Problem: Find the minimum continuous time whose workers process a workload.
 * Approach: Sum worker speeds and divide the workload by the aggregate rate.
 * Time: O(n).
 * Space: O(1).
 */
public class P200_MinimumTaskProcessingTime {
    public static double minimumTime(int[] speeds, long workload) {
        if (speeds == null || speeds.length == 0 || workload < 0L) {
            return -1.0;
        }

        long totalSpeed = 0L;
        for (int speed : speeds) {
            if (speed <= 0) {
                return -1.0;
            }
            if (totalSpeed > Long.MAX_VALUE - (long) speed) {
                return -1.0;
            }
            totalSpeed += speed;
        }

        if (workload == 0L) {
            return 0.0;
        }
        // DECIMAL128 avoids intermediate binary rounding before the public double result.
        return BigDecimal.valueOf(workload)
                .divide(BigDecimal.valueOf(totalSpeed), MathContext.DECIMAL128)
                .doubleValue();
    }

    private static boolean isWithinTolerance(double actual, double expected) {
        return Math.abs(actual - expected) <= 1.0e-12
                * Math.max(1.0, Math.abs(expected));
    }

    public static void main(String[] args) {
        double twoThirds = minimumTime(new int[]{2, 4}, 4L);
        double fiveSixths = minimumTime(new int[]{2, 4}, 5L);
        double fiveThirds = minimumTime(new int[]{2, 4}, 10L);
        if (!isWithinTolerance(twoThirds, 2.0 / 3.0)
                || !isWithinTolerance(fiveSixths, 5.0 / 6.0)
                || !isWithinTolerance(fiveThirds, 5.0 / 3.0)) {
            throw new AssertionError("Sample minimum time mismatch");
        }
        if (minimumTime(null, 4L) != -1.0
                || minimumTime(new int[0], 4L) != -1.0
                || minimumTime(new int[]{2, 0}, 4L) != -1.0
                || minimumTime(new int[]{2, 4}, -1L) != -1.0
                || minimumTime(new int[]{Integer.MAX_VALUE}, Long.MAX_VALUE) <= 0.0) {
            throw new AssertionError("Invalid input mismatch");
        }
        if (minimumTime(new int[]{2, 4}, 0L) != 0.0) {
            throw new AssertionError("Zero workload mismatch");
        }

        System.out.println("Speeds [2,4], workload 4: " + twoThirds);
        System.out.println("Speeds [2,4], workload 5: " + fiveSixths);
        System.out.println("Speeds [2,4], workload 10: " + fiveThirds);
        System.out.println("Null/empty/invalid inputs, zero workload, and large values passed");
    }
}
