package java8.withoutstream.basic;

import java.util.OptionalLong;

/*
 * Problem: Find the maximum sum of a fixed-size contiguous window.
 * Approach: Build the first window, then slide it by adding and removing one value.
 * Time: O(n).
 * Space: O(1).
 */
public class P010_MaximumFixedWindowSum {

    public static OptionalLong maximumWindowSum(int[] values, int k) {
        if (values == null || values.length == 0 || k < 1 || k > values.length) {
            return OptionalLong.empty();
        }

        long windowSum = 0L;
        for (int i = 0; i < k; i++) {
            windowSum += (long) values[i];
        }

        long maximum = windowSum;
        for (int i = k; i < values.length; i++) {
            windowSum += (long) values[i] - (long) values[i - k];
            if (windowSum > maximum) {
                maximum = windowSum;
            }
        }
        return OptionalLong.of(maximum);
    }

    private static void verify(int[] values, int k, long expected) {
        OptionalLong actual = maximumWindowSum(values, k);
        long actualValue = actual.isPresent() ? actual.getAsLong() : Long.MIN_VALUE;
        if (actualValue != expected) {
            throw new AssertionError("Expected " + expected + " but got " + actualValue);
        }
    }

    private static void verifyEmpty(int[] values, int k) {
        if (maximumWindowSum(values, k).isPresent()) {
            throw new AssertionError("Invalid input should have no maximum");
        }
    }

    public static void main(String[] args) {
        verify(new int[]{2, -1, 4, 3}, 2, 7L);
        verify(new int[]{-8, -2, -5, -1}, 3, -8L);
        verify(new int[]{Integer.MAX_VALUE, 1, Integer.MAX_VALUE}, 2, 2147483648L);
        verifyEmpty(new int[]{}, 1);
        verifyEmpty(new int[]{1, 2, 3}, 0);
        verifyEmpty(new int[]{1, 2, 3}, 4);
        verifyEmpty(null, 2);

        System.out.println("maximumWindowSum([2, -1, 4, 3], 2): "
                + maximumWindowSum(new int[]{2, -1, 4, 3}, 2).getAsLong());
        System.out.println("Edge cases: empty, invalid k, negative values, and overflow-safe sums");
    }
}
