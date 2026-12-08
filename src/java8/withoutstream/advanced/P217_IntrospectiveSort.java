package java8.withoutstream.advanced;

import java.util.Arrays;
import java.util.Random;

/**
 * Problem: Sort an integer array in place in ascending order with a worst-case
 * guarantee without random pivots.
 * Approach: Quicksort with median-of-three, switch to heapsort past a logarithmic
 * depth limit, and use insertion sort for small partitions.
 * Time: O(n log n) worst-case. Space: O(log n) recursion/stack plus O(1) data space.
 */
public class P217_IntrospectiveSort {
    private static final int INSERTION_LIMIT = 16;

    public static void introspectiveSort(int[] array) {
        if (array == null) {
            throw new IllegalArgumentException("array must not be null");
        }
        int length = array.length;
        if (length < 2) {
            return;
        }

        int logLimit = 2 * floorLog2(length);
        sort(array, 0, length - 1, logLimit);
    }

    private static void sort(int[] array, int low, int high, int depthLimit) {
        int length = high - low + 1;
        if (length <= INSERTION_LIMIT) {
            insertionSort(array, low, high);
            return;
        }
        if (depthLimit == 0) {
            heapSort(array, low, high);
            return;
        }

        int pivot = medianOfThree(array, low, low + length / 2, high);
        int partition = partition(array, low, high, pivot);
        sort(array, low, partition - 1, depthLimit - 1);
        sort(array, partition + 1, high, depthLimit - 1);
    }

    private static int medianOfThree(int[] array, int a, int b, int c) {
        int valueA = array[a];
        int valueB = array[b];
        int valueC = array[c];
        if ((valueA <= valueB && valueB <= valueC) ||
                (valueC <= valueB && valueB <= valueA)) {
            return valueB;
        }
        if ((valueB <= valueA && valueA <= valueC) ||
                (valueC <= valueA && valueA <= valueB)) {
            return valueA;
        }
        return valueC;
    }

    private static int partition(int[] array, int low, int high, int pivot) {
        // Lomuto partition needs the selected pivot value at the high index.
        int pivotIndex = low;
        while (array[pivotIndex] != pivot) {
            pivotIndex++;
        }
        swap(array, pivotIndex, high);

        int partitionIndex = low;
        for (int i = low; i < high; i++) {
            if (array[i] <= pivot) {
                swap(array, partitionIndex, i);
                partitionIndex++;
            }
        }
        swap(array, partitionIndex, high);
        return partitionIndex;
    }

    private static void insertionSort(int[] array, int low, int high) {
        for (int i = low + 1; i <= high; i++) {
            int value = array[i];
            int j = i - 1;
            while (j >= low && array[j] > value) {
                array[j + 1] = array[j];
                j--;
            }
            array[j + 1] = value;
        }
    }

    private static void heapSort(int[] array, int low, int high) {
        int length = high - low + 1;
        for (int i = length / 2 - 1; i >= 0; i--) {
            siftDown(array, low, i, length);
        }
        for (int end = length - 1; end > 0; end--) {
            swap(array, low, low + end);
            siftDown(array, low, 0, end);
        }
    }

    private static void siftDown(int[] array, int low, int root, int length) {
        while (root * 2 + 1 < length) {
            int child = root * 2 + 1;
            if (child + 1 < length &&
                    array[low + child] < array[low + child + 1]) {
                child++;
            }
            if (array[low + root] >= array[low + child]) {
                return;
            }
            swap(array, low + root, low + child);
            root = child;
        }
    }

    private static int floorLog2(int value) {
        int result = 0;
        while (value > 1) {
            value >>= 1;
            result++;
        }
        return result;
    }

    private static void swap(int[] array, int i, int j) {
        int temporary = array[i];
        array[i] = array[j];
        array[j] = temporary;
    }

    public static void main(String[] args) {
        int[][] cases = {
                {9, 1, 5, 1, -3, 8},
                {},
                {4},
                {1, 2, 3, 4, 5},
                {5, 4, 3, 2, 1},
                {7, 7, 7, 7},
                {Integer.MIN_VALUE, 0, Integer.MAX_VALUE, Integer.MIN_VALUE}
        };
        for (int[] input : cases) {
            int[] copy = Arrays.copyOf(input, input.length);
            introspectiveSort(copy);
            System.out.println(Arrays.toString(input) + " -> " +
                    Arrays.toString(copy));
        }

        verifyRandomizedSortingProperties();

        try {
            introspectiveSort(null);
            System.out.println("Null array: FAILED");
        } catch (IllegalArgumentException exception) {
            System.out.println("Null array: PASSED");
        }
    }

    private static void verifyRandomizedSortingProperties() {
        Random random = new Random(217L);
        int testCount = 1000;
        for (int test = 0; test < testCount; test++) {
            int[] input = new int[random.nextInt(512)];
            for (int i = 0; i < input.length; i++) {
                if (test < testCount / 2) {
                    // A narrow range deliberately exercises duplicate-heavy partitions.
                    input[i] = random.nextInt(31) - 15;
                } else {
                    input[i] = random.nextInt();
                }
            }

            int[] expected = Arrays.copyOf(input, input.length);
            int[] actual = Arrays.copyOf(input, input.length);
            Arrays.sort(expected);
            introspectiveSort(actual);
            if (!Arrays.equals(expected, actual)) {
                throw new AssertionError("Sorting property failed for test " + test);
            }
        }
        System.out.println("Randomized sorting properties: PASSED " +
                "(500 duplicate-heavy, 500 full-range arrays)");
    }
}
