package java8.withoutstream.intermediate;

import java.util.ArrayDeque;
import java.util.Queue;

/*
 * Problem: Count calls in the inclusive window [t-3000, t].
 * Approach: Maintain timestamps in a monotonic FIFO queue and remove calls older than the lower bound.
 * Time: O(n) amortized for n pings.
 * Space: O(n) worst case for retained timestamps.
 */
public class P110_RecentCallCounter {
    private final Queue<Integer> timestamps = new ArrayDeque<Integer>();
    private Integer lastTimestamp;

    public int ping(int timestamp) {
        if (timestamp < 0) {
            throw new IllegalArgumentException("Timestamp must be non-negative");
        }
        if (lastTimestamp != null && timestamp < lastTimestamp.intValue()) {
            throw new IllegalArgumentException("Timestamps must be non-decreasing");
        }

        timestamps.offer(Integer.valueOf(timestamp));
        long lowerBound = timestamp >= 3000L ? (long) timestamp - 3000L : 0L;
        while (!timestamps.isEmpty()
                && ((long) timestamps.peek().intValue()) < lowerBound) {
            timestamps.poll();
        }
        lastTimestamp = Integer.valueOf(timestamp);
        return timestamps.size();
    }

    public static void main(String[] args) {
        P110_RecentCallCounter counter = new P110_RecentCallCounter();
        if (counter.ping(1) != 1 || counter.ping(100) != 2
                || counter.ping(3001) != 3 || counter.ping(3002) != 3) {
            throw new AssertionError("Sample window counts are incorrect");
        }

        P110_RecentCallCounter boundaries = new P110_RecentCallCounter();
        if (boundaries.ping(3000) != 1
                || boundaries.ping(3000) != 2
                || boundaries.ping(6000) != 3) {
            throw new AssertionError("Inclusive boundary or duplicate timestamp mismatch");
        }

        P110_RecentCallCounter spaced = new P110_RecentCallCounter();
        if (spaced.ping(0) != 1
                || spaced.ping(Integer.MAX_VALUE) != 1) {
            throw new AssertionError("Far-apart or overflow boundary mismatch");
        }

        try {
            counter.ping(3001);
            throw new AssertionError("Decreasing timestamp should be rejected");
        } catch (IllegalArgumentException expected) {
            // Boundary validation.
        }
        try {
            new P110_RecentCallCounter().ping(-1);
            throw new AssertionError("Negative timestamp should be rejected");
        } catch (IllegalArgumentException expected) {
            // Boundary validation.
        }

        P110_RecentCallCounter sample = new P110_RecentCallCounter();
        System.out.println("ping(1) = " + sample.ping(1));
        System.out.println("ping(100) = " + sample.ping(100));
        System.out.println("ping(3001) = " + sample.ping(3001));
        System.out.println("ping(3002) = " + sample.ping(3002));
        System.out.println("Inclusive boundary, duplicates, far-apart timestamps, overflow, and invalid input passed");
    }
}
