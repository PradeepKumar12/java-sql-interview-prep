package java8.withoutstream.intermediate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/*
 * Problem: Merge inclusive integer intervals that overlap or touch.
 * Approach: Sort a copied interval set by start/end, then greedily extend the current interval.
 * Time: O(n log n).
 * Space: O(n) for sorted copy and result.
 */
public class P104_MergeOverlappingIntervals {
    public static int[][] merge(int[][] intervals) {
        if (intervals == null || intervals.length == 0) {
            return new int[0][0];
        }

        List<int[]> valid = new ArrayList<int[]>();
        for (int i = 0; i < intervals.length; i++) {
            if (intervals[i] == null || intervals[i].length < 2) {
                continue;
            }
            int start = intervals[i][0];
            int end = intervals[i][1];
            if (start > end) {
                int temporary = start;
                start = end;
                end = temporary;
            }
            valid.add(new int[] {start, end});
        }
        if (valid.isEmpty()) {
            return new int[0][0];
        }

        int[][] copy = valid.toArray(new int[valid.size()][]);
        Arrays.sort(copy, new Comparator<int[]>() {
            public int compare(int[] first, int[] second) {
                int startComparison = Integer.compare(first[0], second[0]);
                if (startComparison != 0) {
                    return startComparison;
                }
                return Integer.compare(first[1], second[1]);
            }
        });

        List<int[]> merged = new ArrayList<int[]>();
        int[] current = copy[0];
        for (int i = 1; i < copy.length; i++) {
            int[] next = copy[i];
            if ((long) next[0] <= (long) current[1] + 1L) {
                current[1] = Math.max(current[1], next[1]);
            } else {
                merged.add(new int[] {current[0], current[1]});
                current = new int[] {next[0], next[1]};
            }
        }
        merged.add(new int[] {current[0], current[1]});
        return merged.toArray(new int[merged.size()][]);
    }

    private static void verify(int[][] input, int[][] expected) {
        int[][] actual = merge(input);
        if (!Arrays.deepEquals(actual, expected)) {
            throw new AssertionError("Expected " + Arrays.deepToString(expected)
                    + " but got " + Arrays.deepToString(actual));
        }
    }

    public static void main(String[] args) {
        verify(new int[][] {{1, 3}, {2, 6}, {8, 10}, {15, 18}},
                new int[][] {{1, 6}, {8, 10}, {15, 18}});
        verify(null, new int[0][]);
        verify(new int[][] {}, new int[0][]);
        verify(new int[][] {null, new int[] {}}, new int[0][]);
        verify(new int[][] {{6, 2}, {1, 5}, {1, 5}}, new int[][] {{1, 6}});
        verify(new int[][] {{-10, -5}, {-4, -1}}, new int[][] {{-10, -1}});
        verify(new int[][] {{Integer.MIN_VALUE, Integer.MIN_VALUE},
                {Integer.MAX_VALUE, Integer.MAX_VALUE}}, new int[][] {
                {Integer.MIN_VALUE, Integer.MIN_VALUE},
                {Integer.MAX_VALUE, Integer.MAX_VALUE}});
        verify(new int[][] {{1, 2}, {3, 4}}, new int[][] {{1, 4}});

        int[][] input = {{1, 3}, {2, 6}, {8, 10}, {15, 18}};
        int[][] result = merge(input);
        System.out.println("Merged intervals: " + Arrays.deepToString(result));
        System.out.println("Null, empty, reversed, duplicate, negative, integer-boundary, and touching cases passed");
    }
}
