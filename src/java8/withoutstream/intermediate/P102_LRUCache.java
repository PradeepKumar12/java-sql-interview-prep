package java8.withoutstream.intermediate;

import java.util.HashMap;
import java.util.Map;

/*
 * Problem: Implement a fixed-capacity least-recently-used cache.
 * Approach: Hash map for lookup and a doubly linked list for recency order.
 * Time: O(1) expected for get and put.
 * Space: O(capacity) entries.
 */
public class P102_LRUCache {
    public static final int NO_RESULT = -1;

    private static final class Node {
        private final Integer key;
        private Integer value;
        private Node previous;
        private Node next;

        private Node(Integer key, Integer value) {
            this.key = key;
            this.value = value;
        }
    }

    private final int capacity;
    private final Map<Integer, Node> entries;
    private Node leastRecent;
    private Node mostRecent;

    public P102_LRUCache(int capacity) {
        this.capacity = Math.max(0, capacity);
        this.entries = new HashMap<Integer, Node>();
    }

    public int get(Integer key) {
        if (key == null) {
            return NO_RESULT;
        }
        Node node = entries.get(key);
        if (node == null) {
            return NO_RESULT;
        }
        moveToMostRecent(node);
        return node.value;
    }

    public void put(Integer key, Integer value) {
        if (key == null || value == null || capacity == 0) {
            return;
        }

        Node existing = entries.get(key);
        if (existing != null) {
            existing.value = value;
            moveToMostRecent(existing);
            return;
        }

        Node node = new Node(key, value);
        entries.put(key, node);
        attachMostRecent(node);

        if (entries.size() > capacity) {
            Node removed = leastRecent;
            detach(removed);
            entries.remove(removed.key);
        }
    }

    private void attachMostRecent(Node node) {
        node.previous = mostRecent;
        node.next = null;
        if (mostRecent != null) {
            mostRecent.next = node;
        } else {
            leastRecent = node;
        }
        mostRecent = node;
    }

    private void moveToMostRecent(Node node) {
        if (node == mostRecent) {
            return;
        }
        detach(node);
        attachMostRecent(node);
    }

    private void detach(Node node) {
        if (node.previous != null) {
            node.previous.next = node.next;
        } else {
            leastRecent = node.next;
        }
        if (node.next != null) {
            node.next.previous = node.previous;
        } else {
            mostRecent = node.previous;
        }
        node.previous = null;
        node.next = null;
    }

    private static void verify(int actual, int expected) {
        if (actual != expected) {
            throw new AssertionError("Expected " + expected + " but got " + actual);
        }
    }

    public static void main(String[] args) {
        P102_LRUCache cache = new P102_LRUCache(2);
        cache.put(1, 10);
        cache.put(2, 20);
        verify(cache.get(1), 10);
        cache.put(3, 30);
        verify(cache.get(2), NO_RESULT);
        verify(cache.get(1), 10);
        cache.put(1, 11);
        verify(cache.get(1), 11);
        cache.put(4, 40);
        verify(cache.get(3), NO_RESULT);

        P102_LRUCache one = new P102_LRUCache(1);
        one.put(5, 50);
        verify(one.get(5), 50);
        one.put(6, 60);
        verify(one.get(5), NO_RESULT);
        verify(one.get(6), 60);
        verify(one.get(null), NO_RESULT);
        one.put(null, 1);
        one.put(7, null);

        P102_LRUCache noCapacity = new P102_LRUCache(0);
        noCapacity.put(1, 1);
        verify(noCapacity.get(1), NO_RESULT);
        P102_LRUCache negativeCapacity = new P102_LRUCache(-1);
        negativeCapacity.put(1, 1);
        verify(negativeCapacity.get(1), NO_RESULT);

        System.out.println("LRU sample: get(1)=" + cache.get(1) + ", get(2)=" + cache.get(2));
        System.out.println("Zero/negative capacity, update, null key/value, capacity-one, and eviction cases passed");
    }
}
