package java8.withoutstream.intermediate;

/*
 * Problem: Validate strict binary-search-tree ordering for every node.
 * Approach: Carry exclusive lower and upper bounds through recursive paths.
 * Time: O(n) for n nodes.
 * Space: O(h) recursion stack for tree height h.
 */
public class P111_ValidateBinarySearchTree {
    private static class TreeNode {
        private final int value;
        private TreeNode left;
        private TreeNode right;

        private TreeNode(int value) {
            this.value = value;
        }
    }

    public static boolean isValidBinarySearchTree(TreeNode root) {
        // A null or empty tree is a valid BST.
        return validate(root, null, null);
    }

    private static boolean validate(TreeNode node, Long lowerBound, Long upperBound) {
        if (node == null) {
            return true;
        }
        long value = node.value;
        if (lowerBound != null && value <= lowerBound.longValue()) {
            return false;
        }
        if (upperBound != null && value >= upperBound.longValue()) {
            return false;
        }
        return validate(node.left, lowerBound, Long.valueOf(value))
                && validate(node.right, Long.valueOf(value), upperBound);
    }

    private static boolean verify() {
        TreeNode valid = new TreeNode(2);
        valid.left = new TreeNode(1);
        valid.right = new TreeNode(3);
        if (!isValidBinarySearchTree(valid)) {
            return false;
        }

        TreeNode invalid = new TreeNode(5);
        invalid.left = new TreeNode(1);
        invalid.right = new TreeNode(4);
        invalid.right.left = new TreeNode(6);
        if (isValidBinarySearchTree(invalid)) {
            return false;
        }

        TreeNode duplicate = new TreeNode(2);
        duplicate.left = new TreeNode(2);
        if (isValidBinarySearchTree(duplicate)) {
            return false;
        }

        TreeNode minimum = new TreeNode(Integer.MIN_VALUE);
        minimum.right = new TreeNode(Integer.MAX_VALUE);
        if (!isValidBinarySearchTree(minimum)) {
            return false;
        }

        TreeNode skewed = new TreeNode(-1);
        TreeNode current = skewed;
        for (int i = 0; i < 1000; i++) {
            current.right = new TreeNode(i);
            current = current.right;
        }
        // Validate the skewed tree would require distinct left and right relationships.
        // Its subtree itself must be checked separately below.
        return isValidBinarySearchTree(null)
                && isValidBinarySearchTree(skewed);
    }

    public static void main(String[] args) {
        if (!verify()) {
            throw new AssertionError("BST validation boundary checks failed");
        }

        TreeNode sample = new TreeNode(2);
        sample.left = new TreeNode(1);
        sample.right = new TreeNode(3);
        System.out.println("Valid sample (2,1,3): " + isValidBinarySearchTree(sample));

        TreeNode invalid = new TreeNode(5);
        invalid.left = new TreeNode(1);
        invalid.right = new TreeNode(4);
        invalid.right.left = new TreeNode(6);
        System.out.println("Invalid sample (5,1,4): " + isValidBinarySearchTree(invalid));
        System.out.println("Empty, duplicate, integer boundaries, and null-node checks passed");
    }
}
