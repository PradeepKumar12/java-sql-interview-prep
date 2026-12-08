package java8.withoutstream.basic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/*
 * Problem: Select the maximum number of mutually non-overlapping intervals.
 * Approach: Sort a copy by finish time and greedily take intervals compatible at touching endpoints.
 * Time: O(n log n) time.
 * Space: O(n) for the sorted copy.
 */
public class P018_IntervalScheduling {

    public static class Interval {
        private final int start;
        private final int end;

        public Interval(int start, int end) {
            this.start = start;
            this.end = end;
        }

        public int getStart() {
            return start;
        }

        public int getEnd() {
            return end;
        }
    }

    public static int maximumNonOverlapping(List<Interval> intervals) {
        if (intervals == null) {
            return 0;
        }

        List<Interval> valid = new ArrayList<Interval>();
        for (Interval interval : intervals) {
            if (interval != null && interval.getStart() <= interval.getEnd()) {
                valid.add(interval);
            }
        }
        Collections.sort(valid, new Comparator<Interval>() {
            public int compare(Interval first, Interval second) {
                int endComparison = Integer.compare(first.getEnd(), second.getEnd());
                if (endComparison != 0) {
                    return endComparison;
                }
                return Integer.compare(first.getStart(), second.getStart());
            }
        });

        int count = 0;
        int lastEnd = Integer.MIN_VALUE;
        for (Interval interval : valid) {
            if (count == 0 || interval.getStart() >= lastEnd) {
                count++;
                lastEnd = interval.getEnd();
            }
        }
        return count;
    }

    private static void verify(int actual, int expected) {
        if (actual != expected) {
            throw new AssertionError("Expected " + expected + " intervals but got " + actual);
        }
    }

    public static void main(String[] args) {
        verify(maximumNonOverlapping(java.util.Arrays.asList(
                new Interval(1, 3), new Interval(2, 4), new Interval(3, 5))), 2);
        verify(maximumNonOverlapping(java.util.Arrays.asList(
                new Interval(1, 2), new Interval(1, 2), new Interval(1, 2))), 1);
        verify(maximumNonOverlapping(java.util.Arrays.asList(
                new Interval(1, 1), new Interval(1, 3), new Interval(3, 3))), 3);
        verify(maximumNonOverlapping(java.util.Arrays.asList(
                new Interval(5, 2), null, new Interval(8, 9))), 1);
        verify(maximumNonOverlapping(null), 0);
        verify(maximumNonOverlapping(java.util.Collections.<Interval>emptyList()), 0);

        System.out.println("Maximum non-overlapping count for [(1,3),(2,4),(3,5)]: " +
                maximumNonOverlapping(java.util.Arrays.asList(
                        new Interval(1, 3), new Interval(2, 4), new Interval(3, 5))));
        System.out.println("Endpoint convention: touching endpoints are compatible");
        System.out.println("Edge cases: empty, null, duplicates, zero-length, invalid intervals passed");
    }
}
