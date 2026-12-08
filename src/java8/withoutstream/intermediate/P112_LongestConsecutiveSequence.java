package java8.withoutstream.intermediate;

import java.util.HashSet;
import java.util.Set;

/*
 * Problem: Return the longest sequence of consecutive integers in an array.
 * Approach: Insert values in a set and grow only from values that have no predecessor.
 * Time: O(n) expected time.
 * Space: O(n) for the set.
 */
public class P112_LongestConsecutiveSequence {
    public static int longestConsecutive(int[] values) {
        if (values == null || values.length == 0) {
            return 0;
        }

        Set<Integer> present = new HashSet<Integer>();
        for (int value : values) {
            present.add(Integer.valueOf(value));
        }

        int longest = 0;
        // Iterate unique values so duplicates cannot repeat a full sequence scan.
        for (Integer boxedValue : present) {
            int value = boxedValue.intValue();
            if (value != Integer.MIN_VALUE
                    && present.contains(Integer.valueOf(value - 1))) {
                continue;
            }

            int current = value;
            int length = 1;
            while (current != Integer.MAX_VALUE
                    && present.contains(Integer.valueOf(current + 1))) {
                current++;
                length++;
            }
            longest = Math.max(longest, length);
        }
        return longest;
    }

    public static void main(String[] args) {
        if (longestConsecutive(new int[]{100, 4, 200, 1, 3, 2}) != 4) {
            throw new AssertionError("Sample sequence mismatch");
        }
        if (longestConsecutive(null) != 0 || longestConsecutive(new int[0]) != 0) {
            throw new AssertionError("Null or empty input mismatch");
        }
        if (longestConsecutive(new int[]{2, 2, 2, 3, 1}) != 3) {
            throw new AssertionError("Duplicate handling mismatch");
        }
        if (longestConsecutive(new int[]{-3, -2, -1, 0}) != 4) {
            throw new AssertionError("Negative sequence mismatch");
        }
        if (longestConsecutive(new int[]{Integer.MIN_VALUE,
                Integer.MIN_VALUE + 1, Integer.MAX_VALUE - 1,
                Integer.MAX_VALUE}) != 2) {
            throw new AssertionError("Integer boundary mismatch");
        }
        int duplicateCount = 10000;
        int sequenceLength = 10000;
        int[] duplicateHeavy = new int[duplicateCount + sequenceLength];
        for (int i = 0; i < duplicateCount; i++) {
            duplicateHeavy[i] = 1;
        }
        for (int i = 0; i < sequenceLength; i++) {
            duplicateHeavy[duplicateCount + i] = i + 1;
        }
        if (longestConsecutive(duplicateHeavy) != sequenceLength) {
            throw new AssertionError("Duplicate-heavy sequence mismatch");
        }

        int[] sample = {100, 4, 200, 1, 3, 2};
        System.out.println("Sample longest sequence: " + longestConsecutive(sample));
        System.out.println("Null, empty, duplicates, negatives, integer boundaries, and duplicate-heavy input passed");
    }
}
