package java8.withoutstream.basic;

import java.util.Arrays;

/*
 * Problem: Sort an integer array in ascending order in place using insertion sort.
 * Approach: Insert each value into the sorted prefix by shifting larger values right.
 * Time: O(n²) worst case, O(n) already-sorted case.
 * Space: O(1) auxiliary space.
 */
public class P007_InsertionSort {

    public static void insertionSort(int[] values) {
        if (values == null) {
            throw new IllegalArgumentException("values must not be null");
        }

        for (int i = 1; i < values.length; i++) {
            int key = values[i];
            int j = i - 1;
            while (j >= 0 && values[j] > key) {
                values[j + 1] = values[j];
                j--;
            }
            values[j + 1] = key;
        }
    }

    private static void verify(int[] values, int[] expected) {
        insertionSort(values);
        if (!Arrays.equals(values, expected)) {
            throw new AssertionError("Expected " + Arrays.toString(expected)
                    + " but got " + Arrays.toString(values));
        }
    }

    public static void main(String[] args) {
        verify(new int[]{5, 2, 4, 1}, new int[]{1, 2, 4, 5});
        verify(new int[]{}, new int[]{});
        verify(new int[]{9}, new int[]{9});
        verify(new int[]{3, 1, 3, 2, 1}, new int[]{1, 1, 2, 3, 3});
        verify(new int[]{1, 2, 3, 4}, new int[]{1, 2, 3, 4});
        verify(new int[]{4, 3, 2, 1}, new int[]{1, 2, 3, 4});

        try {
            insertionSort(null);
            throw new AssertionError("Null input should be rejected");
        } catch (IllegalArgumentException expected) {
            // Explicit null-input validation is verified.
        }

        int[] sample = new int[]{5, 2, 4, 1};
        insertionSort(sample);
        System.out.println("insertionSort([5, 2, 4, 1]): " + Arrays.toString(sample));
        System.out.println("Edge cases: empty, singleton, duplicates, sorted, reverse-sorted, and null");
    }
}
