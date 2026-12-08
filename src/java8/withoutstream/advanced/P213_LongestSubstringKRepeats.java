package java8.withoutstream.advanced;

import java.util.HashMap;
import java.util.Map;

/*
 * Problem: Find the longest substring in which every character repeats at least k times.
 * Approach: Split each segment at code points occurring fewer than k times,
 *           then recursively evaluate the remaining maximal segments.
 * Time: O(n) to O(n log n) typical for divide-and-conquer with bounded splits.
 * Space: O(n) for the code-point array and recursive stack.
 */
public class P213_LongestSubstringKRepeats {
    public static int longestSubstring(String text, int k) {
        if (text == null || k <= 0 || k > text.codePointCount(0, text.length())) {
            return 0;
        }
        int[] codePoints = new int[text.codePointCount(0, text.length())];
        int arrayIndex = 0;
        for (int charIndex = 0; charIndex < text.length();) {
            int codePoint = text.codePointAt(charIndex);
            codePoints[arrayIndex++] = codePoint;
            charIndex += Character.charCount(codePoint);
        }
        return longestSubstring(codePoints, 0, codePoints.length, k);
    }

    private static int longestSubstring(int[] codePoints, int start,
                                        int end, int k) {
        if (end - start < k) {
            return 0;
        }

        Map<Integer, Integer> frequencies = new HashMap<Integer, Integer>();
        for (int index = start; index < end; index++) {
            Integer count = frequencies.get(codePoints[index]);
            frequencies.put(codePoints[index],
                    count == null ? 1 : count + 1);
        }

        for (int index = start; index < end; index++) {
            int codePoint = codePoints[index];
            if (frequency(frequencies, codePoint) < k) {
                int segmentStart = start;
                int maximum = 0;
                for (int position = start; position <= end; position++) {
                    if (position == end
                            || frequency(frequencies, codePoints[position]) < k) {
                        maximum = Math.max(maximum,
                                longestSubstring(codePoints, segmentStart,
                                        position, k));
                        segmentStart = position + 1;
                    }
                }
                return maximum;
            }
        }
        return end - start;
    }

    private static int frequency(Map<Integer, Integer> frequencies,
                                int codePoint) {
        Integer count = frequencies.get(codePoint);
        return count == null ? 0 : count;
    }

    public static void main(String[] args) {
        if (longestSubstring("aaabb", 3) != 3
                || longestSubstring("ababbc", 2) != 5
                || longestSubstring("a", 1) != 1
                || longestSubstring("a", 2) != 0
                || longestSubstring("ab", 2) != 0
                || longestSubstring("aaabb", 1) != 5
                || longestSubstring(null, 2) != 0
                || longestSubstring("", 1) != 0
                || longestSubstring("aa", 0) != 0
                || longestSubstring("aa", -1) != 0
                || longestSubstring("aa", 3) != 0
                || longestSubstring("ababa", 2) != 5
                || longestSubstring("aab", 2) != 2
                || longestSubstring("X\ud83d\ude00X", 2) != 0) {
            throw new AssertionError("Longest substring validation mismatch");
        }

        System.out.println("Longest valid substring in \"aaabb\", k=3: "
                + longestSubstring("aaabb", 3));
        System.out.println("Longest valid substring in \"ababbc\", k=2: "
                + longestSubstring("ababbc", 2));
        System.out.println("Unicode, null, empty, k-bounds, repeated, and unrepeated cases passed");
    }
}
