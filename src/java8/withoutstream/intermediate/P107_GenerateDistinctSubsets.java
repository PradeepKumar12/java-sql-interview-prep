package java8.withoutstream.intermediate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/*
 * Problem: Generate all unique subsets of an integer array containing duplicates.
 * Approach: Sort a copy and recursively build subsets while skipping equal choices at each level.
 * Time: O(n log n + 2^n*n).
 * Space: O(n) recursion/path state plus the returned output.
 */
public class P107_GenerateDistinctSubsets {
    public static List<List<Integer>> generateDistinctSubsets(int[] values) {
        if (values == null) {
            return Collections.emptyList();
        }

        int[] sorted = Arrays.copyOf(values, values.length);
        Arrays.sort(sorted);
        List<List<Integer>> subsets = new ArrayList<List<Integer>>();
        List<Integer> path = new ArrayList<Integer>();
        generate(sorted, 0, path, subsets);
        return subsets;
    }

    private static void generate(int[] values, int start, List<Integer> path,
                                 List<List<Integer>> subsets) {
        subsets.add(new ArrayList<Integer>(path));
        for (int i = start; i < values.length; i++) {
            if (i > start && values[i] == values[i - 1]) {
                continue;
            }
            path.add(values[i]);
            generate(values, i + 1, path, subsets);
            path.remove(path.size() - 1);
        }
    }

    private static void verify(int[] input, int expectedCount) {
        List<List<Integer>> actual = generateDistinctSubsets(input);
        if (actual.size() != expectedCount) {
            throw new AssertionError("Expected " + expectedCount + " subsets but got " + actual.size());
        }
        for (List<Integer> subset : actual) {
            if (actual.indexOf(subset) != actual.lastIndexOf(subset)) {
                throw new AssertionError("Duplicate subset emitted: " + subset);
            }
        }
    }

    public static void main(String[] args) {
        verify(new int[] {1, 2, 2}, 6);
        verify(null, 0);
        verify(new int[] {}, 1);
        verify(new int[] {1, 1, 1, 1}, 5);
        verify(new int[] {-2, 0, -2, 0}, 9);
        verify(new int[] {3, -1, 3, 2, -1}, 18);

        List<List<Integer>> sample = generateDistinctSubsets(new int[] {1, 2, 2});
        System.out.println("[1,2,2] subsets: " + sample);
        System.out.println("Null, empty, all duplicates, negatives, zeros, and duplicate boundaries passed");
    }
}
