package java8.withoutstream.basic;

/*
 * Problem: Find the first occurrence of a target in a sorted array with duplicates.
 * Approach: Use lower-bound binary search and keep searching left after a match.
 * Time: O(log n).
 * Space: O(1).
 */
public class P006_FirstOccurrenceBinarySearch {

    public static int firstOccurrence(int[] values, int target) {
        if (values == null || values.length == 0) {
            return -1;
        }

        int left = 0;
        int right = values.length - 1;
        int result = -1;

        while (left <= right) {
            int middle = left + (right - left) / 2;
            if (values[middle] == target) {
                result = middle;
                right = middle - 1;
            } else if (values[middle] < target) {
                left = middle + 1;
            } else {
                right = middle - 1;
            }
        }
        return result;
    }

    private static void verify(int[] values, int target, int expected) {
        int actualIndex = firstOccurrence(values, target);
        if (actualIndex != expected) {
            throw new AssertionError("Expected " + expected + " but got " + actualIndex);
        }
    }

    public static void main(String[] args) {
        verify(new int[]{1, 2, 2, 2, 5}, 2, 1);
        verify(new int[]{1, 2, 2, 2, 5}, 1, 0);
        verify(new int[]{1, 2, 2, 2, 5}, 5, 4);
        verify(new int[]{1, 2, 2, 2, 5}, 3, -1);
        verify(new int[]{7, 7, 7, 7}, 7, 0);
        verify(new int[]{}, 1, -1);
        verify(null, 1, -1);

        System.out.println("firstOccurrence([1, 2, 2, 2, 5], 2): "
                + firstOccurrence(new int[]{1, 2, 2, 2, 5}, 2));
        System.out.println("Edge cases: empty, null, boundaries, absent, and duplicates");
    }
}
