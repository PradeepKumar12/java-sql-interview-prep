package java8.withoutstream.intermediate;

/*
 * Problem: Implement a stack with constant-time minimum lookup.
 * Approach: Each node stores its value and the minimum for that LIFO level.
 * Time: O(1) for push, pop, top, and getMin.
 * Space: O(n) for the linked stack.
 */
public class P109_MinStack {
    private static class Node {
        private final int value;
        private final int minimum;
        private final Node next;

        private Node(int value, int minimum, Node next) {
            this.value = value;
            this.minimum = minimum;
            this.next = next;
        }
    }

    private Node head;
    private int size;

    public void push(int value) {
        int minimum = head == null ? value : Math.min(value, head.minimum);
        head = new Node(value, minimum, head);
        size++;
    }

    public void pop() {
        if (head == null) {
            throw new IllegalStateException("Cannot pop from an empty stack");
        }
        head = head.next;
        size--;
    }

    public int top() {
        if (head == null) {
            throw new IllegalStateException("Cannot read an empty stack");
        }
        return head.value;
    }

    public int getMin() {
        if (head == null) {
            throw new IllegalStateException("Cannot read the minimum of an empty stack");
        }
        return head.minimum;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    private static void verifyEmptyOperations(P109_MinStack stack) {
        try {
            stack.pop();
            throw new AssertionError("Pop on empty stack should fail");
        } catch (IllegalStateException expected) {
            // Boundary validation.
        }
        try {
            stack.top();
            throw new AssertionError("Top on empty stack should fail");
        } catch (IllegalStateException expected) {
            // Boundary validation.
        }
        try {
            stack.getMin();
            throw new AssertionError("GetMin on empty stack should fail");
        } catch (IllegalStateException expected) {
            // Boundary validation.
        }
    }

    public static void main(String[] args) {
        P109_MinStack stack = new P109_MinStack();
        verifyEmptyOperations(stack);

        stack.push(-2);
        stack.push(0);
        stack.push(-3);
        if (stack.getMin() != -3 || stack.top() != -3) {
            throw new AssertionError("Initial minimum/top mismatch");
        }
        stack.pop();
        if (stack.top() != 0 || stack.getMin() != -2) {
            throw new AssertionError("Minimum not restored after pop");
        }

        P109_MinStack duplicates = new P109_MinStack();
        duplicates.push(Integer.MIN_VALUE);
        duplicates.push(Integer.MIN_VALUE);
        duplicates.push(Integer.MAX_VALUE);
        if (duplicates.getMin() != Integer.MIN_VALUE) {
            throw new AssertionError("Duplicate minimum mismatch");
        }
        duplicates.pop();
        duplicates.pop();
        if (duplicates.top() != Integer.MIN_VALUE || duplicates.getMin() != Integer.MIN_VALUE) {
            throw new AssertionError("Integer boundary/duplicate minimum mismatch");
        }

        P109_MinStack sample = new P109_MinStack();
        sample.push(-2);
        sample.push(0);
        sample.push(-3);
        System.out.println("getMin after pushes: " + sample.getMin());
        sample.pop();
        System.out.println("top after pop: " + sample.top());
        System.out.println("getMin after pop: " + sample.getMin());
        System.out.println("Empty operations, negative values, duplicate minima, and integer boundaries passed");
    }
}
