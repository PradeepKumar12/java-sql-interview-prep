package java8.withoutstream.intermediate;

/*
 * Problem: Count sorted-array index triplets whose sum is below a target.
 * Approach: Fix the first index and use converging pointers with long arithmetic.
 * Time: O(n^2) time.
 * Space: O(1) auxiliary space.
 */
public class P115_CountTripletsBelowTarget {
    public static long countTripletsBelowTarget(int[] values, long target) {
        if (values == null) {
            throw new IllegalArgumentException("Values must not be null");
        }
        if (values.length < 3) {
            return 0L;
        }
        for (int i = 1; i < values.length; i++) {
            if (values[i - 1] > values[i]) {
                throw new IllegalArgumentException("Values must be sorted");
            }
        }

        long count = 0L;
        for (int i = 0; i < values.length - 2; i++) {
            int left = i + 1;
            int right = values.length - 1;
            while (left < right) {
                long sum = (long) values[i] + (long) values[left]
                        + (long) values[right];
                if (sum < target) {
                    long additions = (long) right - (long) left;
                    if (count > Long.MAX_VALUE - additions) {
                        throw new ArithmeticException("Triplet count exceeds long range");
                    }
                    count += additions;
                    left++;
                } else {
                    right--;
                }
            }
        }
        return count;
    }

    public static void main(String[] args) {
        if (countTripletsBelowTarget(new int[]{-2, 0, 1, 3}, 2L) != 2L) {
            throw new AssertionError("Sample mismatch");
        }
        if (countTripletsBelowTarget(new int[]{1, 2}, 10L) != 0L
                || countTripletsBelowTarget(new int[]{}, 10L) != 0L) {
            throw new AssertionError("Short-array mismatch");
        }
        if (countTripletsBelowTarget(new int[]{1, 1, 1, 1}, 4L) != 4L) {
            throw new AssertionError("Duplicate index-combination mismatch");
        }
        if (countTripletsBelowTarget(
                new int[]{Integer.MIN_VALUE, Integer.MIN_VALUE, 0, 0},
                0L) != 4L) {
            throw new AssertionError("Long-sum arithmetic mismatch");
        }
        try {
            countTripletsBelowTarget(null, 0L);
            throw new AssertionError("Null array should be rejected");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }
        try {
            countTripletsBelowTarget(new int[]{2, 1, 0}, 3L);
            throw new AssertionError("Unsorted array should be rejected");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }

        System.out.println("[-2, 0, 1, 3], target 2 -> "
                + countTripletsBelowTarget(new int[]{-2, 0, 1, 3}, 2L));
        System.out.println("Duplicates, negatives, boundaries, null, and sorted-invariant cases passed");
    }
}
