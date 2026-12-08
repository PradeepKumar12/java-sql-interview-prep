package java8.withoutstream.intermediate;

import java.util.Arrays;

/*
 * Problem: Sort an integer array in place with a three-way partition.
 * Approach: Choose a middle pivot, partition lower/pivot/greater regions, and recurse only outside equal pivots.
 * Time: O(n log n) average and O(n^2) worst; O(log n) stack average and O(n) worst.
 * Space: O(log n) expected recursion space.
 */
public class P100_ThreeWayQuickSort {
    public static void sort(int[] values) {
        if (values == null) {
            throw new IllegalArgumentException("Array must not be null");
        }
        if (values.length > 1) {
            quickSort(values, 0, values.length - 1);
        }
    }

    private static void quickSort(int[] values, int low, int high) {
        if (low >= high) {
            return;
        }

        int pivot = values[low + ((high - low) >>> 1)];
        int less = low;
        int index = low;
        int greater = high;

        while (index <= greater) {
            if (values[index] < pivot) {
                swap(values, less++, index++);
            } else if (values[index] > pivot) {
                swap(values, index, greater--);
            } else {
                index++;
            }
        }

        if (low < less - 1) {
            quickSort(values, low, less - 1);
        }
        if (greater + 1 < high) {
            quickSort(values, greater + 1, high);
        }
    }

    private static void swap(int[] values, int first, int second) {
        int temporary = values[first];
        values[first] = values[second];
        values[second] = temporary;
    }

    private static void verify(int[] values, int[] expected) {
        sort(values);
        if (!Arrays.equals(values, expected)) {
            throw new AssertionError("Expected " + Arrays.toString(expected)
                    + " but got " + Arrays.toString(values));
        }
    }

    public static void main(String[] args) {
        verify(new int[] {3, -1, 3, 2, -1, 3}, new int[] {-1, -1, 2, 3, 3, 3});
        verify(new int[] {}, new int[] {});
        verify(new int[] {7}, new int[] {7});
        verify(new int[] {4, 4, 4, 4}, new int[] {4, 4, 4, 4});
        verify(new int[] {5, 1, 4, 2, 3}, new int[] {1, 2, 3, 4, 5});
        verify(new int[] {Integer.MIN_VALUE, Integer.MAX_VALUE, 0},
                new int[] {Integer.MIN_VALUE, 0, Integer.MAX_VALUE});

        try {
            sort(null);
            throw new AssertionError("Expected null validation failure");
        } catch (IllegalArgumentException expected) {
            // Expected explicit failure.
        }

        int[] values = {3, -1, 3, 2, -1, 3};
        sort(values);
        System.out.println("Sorted: " + Arrays.toString(values));
        System.out.println("Empty, singleton, equal, distinct, null, and integer-boundary cases passed");
    }
}
