package java8.withoutstream.basic;

import java.util.OptionalInt;
import java.util.PriorityQueue;

/*
 * Problem: Return the kth-largest value from an integer array using a bounded min-heap.
 * Approach: Keep the k largest seen values in a min-heap; the root is the kth-largest.
 * Time: O(n log k) time.
 * Space: O(k) heap storage.
 */
public class P016_KthLargestWithHeap {

    public static OptionalInt findKthLargest(int[] values, int k) {
        if (values == null || values.length == 0 || k < 1 || k > values.length) {
            return OptionalInt.empty();
        }

        PriorityQueue<Integer> minHeap = new PriorityQueue<Integer>();
        for (int value : values) {
            if (minHeap.size() < k) {
                minHeap.offer(value);
            } else if (value > minHeap.peek()) {
                minHeap.poll();
                minHeap.offer(value);
            }
        }
        return minHeap.isEmpty() ? OptionalInt.empty() : OptionalInt.of(minHeap.peek());
    }

    private static void verify(OptionalInt actual, int expected) {
        if (!actual.isPresent() || actual.getAsInt() != expected) {
            throw new AssertionError("Expected " + expected + " but got " + actual);
        }
    }

    private static void verifyAbsent(OptionalInt actual) {
        if (actual.isPresent()) {
            throw new AssertionError("Expected no kth-largest value but got " + actual.getAsInt());
        }
    }

    public static void main(String[] args) {
        verify(findKthLargest(new int[] {7, 2, 9, 4, 1}, 2), 7);
        verify(findKthLargest(new int[] {5, 5, 5}, 2), 5);
        verify(findKthLargest(new int[] {-9, -1, -4}, 1), -1);
        verifyAbsent(findKthLargest(null, 1));
        verifyAbsent(findKthLargest(new int[] {}, 1));
        verifyAbsent(findKthLargest(new int[] {1, 2}, 0));
        verifyAbsent(findKthLargest(new int[] {1, 2}, 3));

        System.out.println("Kth largest [7,2,9,4,1], k=2: " + findKthLargest(new int[] {7, 2, 9, 4, 1}, 2).getAsInt());
        System.out.println("Edge cases: null, empty, invalid k, negatives, duplicates passed");
    }
}
