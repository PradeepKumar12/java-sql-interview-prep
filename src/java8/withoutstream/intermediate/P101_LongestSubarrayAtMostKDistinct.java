package java8.withoutstream.intermediate;

import java.util.HashMap;
import java.util.Map;

/*
 * Problem: Return the longest contiguous subarray containing at most k distinct integers.
 * Approach: Sliding window with a frequency map; shrink from the left until distinct count is k or fewer.
 * Time: O(n) expected time.
 * Space: O(k) for the frequency map.
 */
public class P101_LongestSubarrayAtMostKDistinct {
    public static int longestSubarray(int[] values, int k) {
        if (values == null || values.length == 0 || k <= 0) {
            return 0;
        }

        Map<Integer, Integer> frequencies = new HashMap<Integer, Integer>();
        int left = 0;
        int best = 0;

        for (int right = 0; right < values.length; right++) {
            Integer count = frequencies.get(values[right]);
            frequencies.put(values[right], count == null ? 1 : count + 1);

            while (frequencies.size() > k) {
                count = frequencies.get(values[left]);
                if (count == 1) {
                    frequencies.remove(values[left]);
                } else {
                    frequencies.put(values[left], count - 1);
                }
                left++;
            }
            best = Math.max(best, right - left + 1);
        }
        return best;
    }

    private static void verify(int[] values, int k, int expected) {
        int actual = longestSubarray(values, k);
        if (actual != expected) {
            throw new AssertionError("Expected " + expected + " but got " + actual);
        }
    }

    public static void main(String[] args) {
        verify(new int[] {1, 2, 1, 3, 2, 1}, 2, 3);
        verify(null, 2, 0);
        verify(new int[] {}, 2, 0);
        verify(new int[] {1, 2, 3}, 0, 0);
        verify(new int[] {1, 2, 3}, -1, 0);
        verify(new int[] {1, 2, 3}, 10, 3);
        verify(new int[] {-1, 0, -1, 0}, 1, 1);
        verify(new int[] {7, 7, 7}, 1, 3);
        verify(new int[] {Integer.MIN_VALUE, Integer.MAX_VALUE, 0}, 2, 2);

        System.out.println("Longest length: " + longestSubarray(
                new int[] {1, 2, 1, 3, 2, 1}, 2));
        System.out.println("Null, empty, non-positive k, k-too-large, negative, duplicate, and boundary cases passed");
    }
}
