package java8.withoutstream.basic;

import java.util.Optional;

/*
 * Problem: Find a pair of distinct indices whose values sum to a target.
 * Approach: Move two pointers inward; compare using a long to avoid integer overflow.
 * Time: O(n).
 * Space: O(1) auxiliary space.
 */
public class P009_TwoSumSortedArray {

    public static final class Pair {
        private final int leftIndex;
        private final int rightIndex;

        private Pair(int leftIndex, int rightIndex) {
            this.leftIndex = leftIndex;
            this.rightIndex = rightIndex;
        }

        public int getLeftIndex() {
            return leftIndex;
        }

        public int getRightIndex() {
            return rightIndex;
        }

        @Override
        public String toString() {
            return "(" + leftIndex + ", " + rightIndex + ")";
        }
    }

    public static Optional<Pair> findPair(int[] values, int target) {
        if (values == null || values.length < 2) {
            return Optional.empty();
        }

        int left = 0;
        int right = values.length - 1;
        while (left < right) {
            long sum = (long) values[left] + (long) values[right];
            if (sum == target) {
                return Optional.of(new Pair(left, right));
            }
            if (sum < target) {
                left++;
            } else {
                right--;
            }
        }
        return Optional.empty();
    }

    private static void verify(int[] values, int target, String expected) {
        Optional<Pair> actual = findPair(values, target);
        String actualText = actual.isPresent() ? actual.get().toString() : "none";
        if (!actualText.equals(expected)) {
            throw new AssertionError("Expected " + expected + " but got " + actualText);
        }
    }

    public static void main(String[] args) {
        verify(new int[]{1, 2, 4, 7}, 6, "(1, 2)");
        verify(new int[]{1, 1, 2, 3}, 2, "(0, 1)");
        verify(new int[]{-5, -2, 1, 4}, -7, "(0, 1)");
        verify(new int[]{1, 3, 5, 7}, 20, "none");
        verify(new int[]{1}, 2, "none");
        verify(null, 2, "none");

        Optional<Pair> overflowSafe = findPair(
                new int[]{Integer.MIN_VALUE, Integer.MAX_VALUE}, -1);
        if (!overflowSafe.isPresent()
                || overflowSafe.get().getLeftIndex() != 0
                || overflowSafe.get().getRightIndex() != 1) {
            throw new AssertionError("Overflow-safe pair search failed");
        }

        System.out.println("findPair([1, 2, 4, 7], 6): "
                + findPair(new int[]{1, 2, 4, 7}, 6).get());
        System.out.println("Edge cases: null, fewer than two, duplicates, negative, overflow-safe");
    }
}
