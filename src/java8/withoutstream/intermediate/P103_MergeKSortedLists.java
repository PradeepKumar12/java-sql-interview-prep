package java8.withoutstream.intermediate;

import java.util.Comparator;
import java.util.PriorityQueue;

/*
 * Problem: Merge k sorted singly linked lists.
 * Approach: Min-heap keeps the smallest unmerged head; append nodes directly without copying values.
 * Time: O(n log k), where n is the total node count.
 * Space: O(k) heap entries.
 */
public class P103_MergeKSortedLists {
    public static class ListNode {
        public int val;
        public ListNode next;

        public ListNode(int val) {
            this.val = val;
        }

        public ListNode(int val, ListNode next) {
            this.val = val;
            this.next = next;
        }
    }

    private static class HeapEntry {
        private final ListNode node;
        private final int listIndex;

        private HeapEntry(ListNode node, int listIndex) {
            this.node = node;
            this.listIndex = listIndex;
        }
    }

    public static ListNode mergeKLists(ListNode[] lists) {
        if (lists == null || lists.length == 0) {
            return null;
        }

        PriorityQueue<HeapEntry> heap = new PriorityQueue<HeapEntry>(
                11, new Comparator<HeapEntry>() {
                    public int compare(HeapEntry first, HeapEntry second) {
                        int valueComparison = Integer.compare(first.node.val, second.node.val);
                        if (valueComparison != 0) {
                            return valueComparison;
                        }
                        return Integer.compare(first.listIndex, second.listIndex);
                    }
                });

        for (int i = 0; i < lists.length; i++) {
            if (lists[i] != null) {
                heap.offer(new HeapEntry(lists[i], i));
            }
        }

        ListNode head = null;
        ListNode tail = null;
        while (!heap.isEmpty()) {
            HeapEntry entry = heap.poll();
            ListNode selected = entry.node;
            if (selected.next != null) {
                heap.offer(new HeapEntry(selected.next, entry.listIndex));
            }
            selected.next = null;

            if (tail == null) {
                head = selected;
            } else {
                tail.next = selected;
            }
            tail = selected;
        }
        return head;
    }

    private static ListNode of(int... values) {
        ListNode head = null;
        ListNode tail = null;
        for (int value : values) {
            ListNode node = new ListNode(value);
            if (tail == null) {
                head = node;
            } else {
                tail.next = node;
            }
            tail = node;
        }
        return head;
    }

    private static void verify(ListNode[] lists, int[] expected) {
        ListNode actual = mergeKLists(lists);
        int index = 0;
        while (actual != null) {
            if (index >= expected.length || actual.val != expected[index]) {
                throw new AssertionError("Unexpected merged list");
            }
            index++;
            actual = actual.next;
        }
        if (index != expected.length) {
            throw new AssertionError("Merged list length differs");
        }
    }

    public static void main(String[] args) {
        verify(new ListNode[] {
                of(1, 4, 5), of(1, 3, 4), of(2, 6)
        }, new int[] {1, 1, 2, 3, 4, 4, 5, 6});
        verify(null, new int[] {});
        verify(new ListNode[] {}, new int[] {});
        verify(new ListNode[] {null, of(2), null}, new int[] {2});
        verify(new ListNode[] {of()}, new int[] {});
        verify(new ListNode[] {of(-3, 0, 4), of(-3, 0, 4)}, new int[] {-3, -3, 0, 0, 4, 4});

        ListNode result = mergeKLists(new ListNode[] {of(1, 4, 5), of(1, 3, 4), of(2, 6)});
        System.out.print("Merged: ");
        while (result != null) {
            System.out.print(result.val);
            if (result.next != null) {
                System.out.print(" -> ");
            }
            result = result.next;
        }
        System.out.println();
        System.out.println("Null array, empty, null entries, duplicates, negative values, and singleton cases passed");
    }
}
