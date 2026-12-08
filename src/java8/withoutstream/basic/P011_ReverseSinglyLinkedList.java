package java8.withoutstream.basic;

/*
 * Problem: Reverse a singly linked list iteratively.
 * Approach: Rewire each node to point to its previous node.
 * Time: O(n).
 * Space: O(1) auxiliary space.
 */
public class P011_ReverseSinglyLinkedList {

    public static final class Node {
        public final int value;
        public Node next;

        public Node(int value) {
            this.value = value;
        }
    }

    public static Node reverse(Node head) {
        Node previous = null;
        Node current = head;

        while (current != null) {
            Node next = current.next;
            current.next = previous;
            previous = current;
            current = next;
        }
        return previous;
    }

    private static Node createList(int... values) {
        Node head = null;
        Node tail = null;
        for (int value : values) {
            Node node = new Node(value);
            if (head == null) {
                head = node;
            } else {
                tail.next = node;
            }
            tail = node;
        }
        return head;
    }

    private static String describe(Node head, int expectedLength) {
        StringBuilder result = new StringBuilder();
        Node current = head;
        int count = 0;
        while (current != null) {
            if (count > 0) {
                result.append(" -> ");
            }
            result.append(current.value);
            current = current.next;
            count++;
            if (count > expectedLength) {
                throw new AssertionError("Unexpected cycle in reversed list");
            }
        }
        if (count != expectedLength) {
            throw new AssertionError("Unexpected list length: " + count);
        }
        return result.length() == 0 ? "empty" : result.toString();
    }

    private static void verify(int[] input, int[] expected) {
        Node reversed = reverse(createList(input));
        if (expected.length == 0) {
            if (reversed != null) {
                throw new AssertionError("Expected an empty list");
            }
            return;
        }
        StringBuilder expectedValues = new StringBuilder();
        for (int i = 0; i < expected.length; i++) {
            if (i > 0) {
                expectedValues.append(" -> ");
            }
            expectedValues.append(expected[i]);
        }
        String actual = describe(reversed, expected.length);
        if (!expectedValues.toString().equals(actual)) {
            throw new AssertionError("Expected " + expectedValues + " but got " + actual);
        }
    }

    public static void main(String[] args) {
        verify(new int[]{1, 2, 3}, new int[]{3, 2, 1});
        verify(new int[]{}, new int[]{});
        verify(new int[]{7}, new int[]{7});
        verify(new int[]{4, 4, 9}, new int[]{9, 4, 4});

        System.out.println("Reversed list: " + describe(reverse(createList(1, 2, 3)), 3));
        System.out.println("Edge cases: null head, one node, duplicate values, and cycle check passed");
    }
}
