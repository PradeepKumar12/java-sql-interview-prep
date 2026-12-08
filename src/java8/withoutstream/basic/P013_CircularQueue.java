package java8.withoutstream.basic;

import java.util.OptionalInt;

/*
 * Problem: Implement a fixed-capacity integer circular queue.
 * Approach: Track the head and element count; derive the next tail by modular arithmetic.
 * Time: O(1) per enqueue, dequeue, and state check.
 * Space: O(capacity).
 */
public class P013_CircularQueue {

    private final int[] elements;
    private int head;
    private int size;

    public P013_CircularQueue(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Capacity cannot be negative");
        }
        elements = new int[capacity];
    }

    public boolean enqueue(int value) {
        if (isFull()) {
            return false;
        }
        int tail = (head + size) % elements.length;
        elements[tail] = value;
        size++;
        return true;
    }

    public OptionalInt dequeue() {
        if (isEmpty()) {
            return OptionalInt.empty();
        }
        int value = elements[head];
        head = (head + 1) % elements.length;
        size--;
        return OptionalInt.of(value);
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean isFull() {
        return size == elements.length;
    }

    private static void expectValue(P013_CircularQueue queue, int expected) {
        OptionalInt actual = queue.dequeue();
        if (!actual.isPresent() || actual.getAsInt() != expected) {
            throw new AssertionError("Expected dequeued value " + expected);
        }
    }

    private static void verifyNegativeCapacityRejected() {
        try {
            new P013_CircularQueue(-1);
            throw new AssertionError("Negative capacity should be rejected");
        } catch (IllegalArgumentException expected) {
            // Invalid capacities are rejected before allocating the backing array.
        }
    }

    public static void main(String[] args) {
        P013_CircularQueue queue = new P013_CircularQueue(2);
        if (!queue.enqueue(4) || !queue.enqueue(9) || queue.enqueue(12) || !queue.isFull()) {
            throw new AssertionError("Enqueue/full behavior failed");
        }
        expectValue(queue, 4);
        if (!queue.enqueue(12)) {
            throw new AssertionError("Wraparound enqueue failed");
        }
        expectValue(queue, 9);
        expectValue(queue, 12);
        if (!queue.isEmpty() || queue.dequeue().isPresent()) {
            throw new AssertionError("Empty dequeue behavior failed");
        }

        P013_CircularQueue zeroCapacity = new P013_CircularQueue(0);
        if (!zeroCapacity.isEmpty() || !zeroCapacity.isFull() || zeroCapacity.enqueue(1)
                || zeroCapacity.dequeue().isPresent()) {
            throw new AssertionError("Zero-capacity behavior failed");
        }
        verifyNegativeCapacityRejected();

        System.out.println("Capacity 2 dequeue order: 4, 9, 12 (after wraparound)");
        System.out.println("Edge cases: full, empty, wraparound, zero capacity, and negative capacity passed");
    }
}
