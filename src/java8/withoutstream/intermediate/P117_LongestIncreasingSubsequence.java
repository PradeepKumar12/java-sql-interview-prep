package java8.withoutstream.intermediate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/*
 * Problem: Reconstruct one longest strictly increasing subsequence.
 * Approach: Maintain tails and predecessor indices, then backtrack the final tail.
 * Time: O(n log n) time.
 * Space: O(n) space.
 */
public class P117_LongestIncreasingSubsequence {
    public static List<Integer> longestIncreasingSubsequence(int[] values) {
        if (values == null) {
            throw new IllegalArgumentException("Values must not be null");
        }
        if (values.length == 0) {
            return Collections.emptyList();
        }

        int[] tails = new int[values.length];
        int[] tailIndices = new int[values.length];
        int[] predecessors = new int[values.length];
        Arrays.fill(predecessors, -1);
        int length = 0;

        for (int i = 0; i < values.length; i++) {
            int low = 0;
            int high = length;
            while (low < high) {
                int middle = low + (high - low) / 2;
                if (tails[middle] < values[i]) {
                    low = middle + 1;
                } else {
                    high = middle;
                }
            }
            if (low > 0) {
                predecessors[i] = tailIndices[low - 1];
            }
            tails[low] = values[i];
            tailIndices[low] = i;
            if (low == length) {
                length++;
            }
        }

        List<Integer> result = new ArrayList<Integer>();
        int index = tailIndices[length - 1];
        while (index != -1) {
            result.add(Integer.valueOf(values[index]));
            index = predecessors[index];
        }
        Collections.reverse(result);
        return result;
    }

    public static void main(String[] args) {
        int[] sample = {10, 9, 2, 5, 3, 7, 101, 18};
        List<Integer> sampleResult = longestIncreasingSubsequence(sample);
        if (!sampleResult.equals(Arrays.asList(2, 3, 7, 18))
                && !sampleResult.equals(Arrays.asList(2, 3, 7, 101))) {
            throw new AssertionError("Sample LIS mismatch: " + sampleResult);
        }
        if (!longestIncreasingSubsequence(new int[]{}).isEmpty()
                || !longestIncreasingSubsequence(new int[]{-5}).equals(
                        Arrays.asList(Integer.valueOf(-5)))) {
            throw new AssertionError("Empty or one-element mismatch");
        }
        if (longestIncreasingSubsequence(
                new int[]{5, 4, 3, 2, 1}).size() != 1) {
            throw new AssertionError("Strictly decreasing mismatch");
        }
        if (longestIncreasingSubsequence(
                new int[]{1, 2, 2, 3}).size() != 3) {
            throw new AssertionError("Duplicate mismatch");
        }
        try {
            longestIncreasingSubsequence(null);
            throw new AssertionError("Null array should be rejected");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }

        System.out.println("Sample LIS: " + sampleResult);
        System.out.println("Empty, one element, decreasing, duplicates, and null cases passed");
    }
}
