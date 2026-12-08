package java8.withoutstream.advanced;

import java.util.HashMap;
import java.util.Map;

/**
 * Problem: Deep-copy a linked list with next and random pointers.
 * Approach: Map each original node to a clone in one pass, then set every link
 * through the same map; mapping avoids losing identity or random targets.
 * Time: O(n). Space: O(n).
 */
public class P214_CloneRandomPointerList {
    public static class Node {
        public int value;
        public Node next;
        public Node random;

        public Node(int value) {
            this.value = value;
        }
    }

    public static Node cloneList(Node head) {
        if (head == null) {
            return null;
        }

        Map<Node, Node> clones = new HashMap<Node, Node>();
        Node current = head;
        while (current != null) {
            clones.put(current, new Node(current.value));
            current = current.next;
        }

        current = head;
        while (current != null) {
            Node clone = clones.get(current);
            clone.next = clones.get(current.next);
            clone.random = clones.get(current.random);
            current = current.next;
        }
        return clones.get(head);
    }

    private static boolean verifyIndependent(Node original, Node clone) {
        Map<Node, Node> originalToClone = new HashMap<Node, Node>();
        Node a = original;
        Node b = clone;
        while (a != null) {
            if (b == null || a == b || a.value != b.value) {
                return false;
            }
            originalToClone.put(a, b);
            a = a.next;
            b = b.next;
        }
        if (b != null) {
            return false;
        }

        a = original;
        b = clone;
        while (a != null) {
            if (b.next != originalToClone.get(a.next)) {
                return false;
            }
            if (b.random != originalToClone.get(a.random)) {
                return false;
            }
            a = a.next;
            b = b.next;
        }
        return true;
    }

    public static void main(String[] args) {
        Node a = new Node(1);
        Node b = new Node(2);
        Node c = new Node(3);
        a.next = b;
        b.next = c;
        a.random = c;
        b.random = b;
        c.random = null;

        Node cloned = cloneList(a);
        System.out.println("Clone independent: " + verifyIndependent(a, cloned));
        System.out.println("Self-random preserved: " + (cloned.next.random == cloned.next));
        System.out.println("Null head clone: " + (cloneList(null) == null));
    }
}
