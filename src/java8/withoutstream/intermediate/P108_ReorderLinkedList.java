package java8.withoutstream.intermediate;

/*
 * Problem: Reorder a singly linked list in place.
 * Approach: Split at the middle, reverse the second half, then merge both halves alternately.
 * Time: O(n).
 * Space: O(1) auxiliary state.
 */
public class P108_ReorderLinkedList {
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

    public static void reorderList(ListNode head) {
        if (head == null || head.next == null) {
            return;
        }

        ListNode slow = head;
        ListNode fast = head;
        while (fast.next != null && fast.next.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }

        ListNode second = slow.next;
        slow.next = null;
        second = reverse(second);

        ListNode first = head;
        while (second != null) {
            ListNode firstNext = first.next;
            ListNode secondNext = second.next;
            first.next = second;
            second.next = firstNext;
            first = firstNext;
            second = secondNext;
        }
    }

    private static ListNode reverse(ListNode head) {
        ListNode previous = null;
        while (head != null) {
            ListNode next = head.next;
            head.next = previous;
            previous = head;
            head = next;
        }
        return previous;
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

    private static void verify(ListNode head, int[] expected) {
        reorderList(head);
        int index = 0;
        while (head != null) {
            if (index >= expected.length || head.val != expected[index]) {
                throw new AssertionError("Unexpected reordered value");
            }
            index++;
            head = head.next;
        }
        if (index != expected.length) {
            throw new AssertionError("Reordered list length differs");
        }
    }

    public static void main(String[] args) {
        verify(null, new int[] {});
        verify(of(1), new int[] {1});
        verify(of(1, 2), new int[] {1, 2});
        verify(of(1, 2, 3, 4, 5), new int[] {1, 5, 2, 4, 3});
        verify(of(1, 2, 3, 4), new int[] {1, 4, 2, 3});
        verify(of(-3, -3, 0, 7, 7), new int[] {-3, 7, -3, 7, 0});

        ListNode sample = of(1, 2, 3, 4, 5);
        reorderList(sample);
        System.out.print("Reordered 1 -> 2 -> 3 -> 4 -> 5: ");
        while (sample != null) {
            System.out.print(sample.val);
            if (sample.next != null) {
                System.out.print(" -> ");
            }
            sample = sample.next;
        }
        System.out.println();
        System.out.println("Null, singleton, doubleton, even, odd, negative, duplicate, and in-place boundaries passed");
    }
}
