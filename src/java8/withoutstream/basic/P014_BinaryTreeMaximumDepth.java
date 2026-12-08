package java8.withoutstream.basic;

/*
 * Problem: Find the number of nodes on the longest root-to-leaf path.
 * Approach: Recursively take one plus the greater depth of the two subtrees.
 * Time Complexity: O(n), where n is the number of nodes.
 * Space Complexity: O(h), where h is the height of the tree (recursive call stack).
 */
public class P014_BinaryTreeMaximumDepth {

    public static final class Node {
        private final int value;
        public Node left;
        public Node right;

        public Node(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }
    }

    public static int maximumDepth(Node root) {
        if (root == null) {
            return 0;
        }

        return 1 + Math.max(
                maximumDepth(root.left),
                maximumDepth(root.right)
        );
    }

    private static void verify(Node root, int expected) {
        int actual = maximumDepth(root);

        if (actual != expected) {
            throw new AssertionError(
                    "Expected depth " + expected + " but got " + actual
            );
        }
    }

    public static void main(String[] args) {

        // Sample Tree
        //         1
        //        /
        //       2
        //      /
        //     3
        Node root = new Node(1);
        root.left = new Node(2);
        root.left.left = new Node(3);

        verify(root, 3);
        verify(null, 0);
        verify(new Node(8), 1);

        // Left Skewed Tree
        Node leftSkewed = new Node(1);
        leftSkewed.left = new Node(2);
        leftSkewed.left.left = new Node(3);

        verify(leftSkewed, 3);

        // Right Skewed Tree
        Node rightSkewed = new Node(1);
        rightSkewed.right = new Node(2);
        rightSkewed.right.right = new Node(3);

        verify(rightSkewed, 3);

        System.out.println("Root node value: " + root.getValue());
        System.out.println("Maximum depth of sample tree: " + maximumDepth(root));
        System.out.println(
                "Edge cases passed: empty tree, single-node tree, left-skewed tree, and right-skewed tree"
        );
    }
}