package java8.withoutstream.advanced;

/*
 * Problem: Serialize and deserialize a binary tree losslessly.
 * Approach: Preorder traversal writes "N;" for nulls and integers as "value;";
 *           deserialization consumes the same preorder token stream.
 * Time: O(n) for each operation.
 * Space: O(n) serialized and reconstruction space.
 */
public class P206_SerializeBinaryTree {
    public static class TreeNode {
        public final int value;
        public TreeNode left;
        public TreeNode right;

        public TreeNode(int value) {
            this.value = value;
        }

        public TreeNode(int value, TreeNode left, TreeNode right) {
            this.value = value;
            this.left = left;
            this.right = right;
        }
    }

    public static String serialize(TreeNode root) {
        StringBuilder encoded = new StringBuilder();
        appendPreorder(root, encoded);
        return encoded.toString();
    }

    private static void appendPreorder(TreeNode node, StringBuilder encoded) {
        if (node == null) {
            encoded.append("N;");
            return;
        }
        encoded.append(node.value).append(';');
        appendPreorder(node.left, encoded);
        appendPreorder(node.right, encoded);
    }

    public static TreeNode deserialize(String serialized) {
        if (serialized == null) {
            return null;
        }
        Decoder decoder = new Decoder(serialized);
        TreeNode root = decoder.readNode();
        if (!decoder.valid || decoder.position != serialized.length()) {
            return null;
        }
        return root;
    }

    private static class Decoder {
        private final String serialized;
        private int position;
        private boolean valid = true;

        Decoder(String serialized) {
            this.serialized = serialized;
        }

        TreeNode readNode() {
            if (!valid || position >= serialized.length()) {
                valid = false;
                return null;
            }
            int delimiter = serialized.indexOf(';', position);
            if (delimiter < 0) {
                valid = false;
                return null;
            }
            String token = serialized.substring(position, delimiter);
            position = delimiter + 1;
            if ("N".equals(token)) {
                return null;
            }
            try {
                int value = Integer.parseInt(token);
                TreeNode node = new TreeNode(value);
                node.left = readNode();
                node.right = readNode();
                return node;
            } catch (NumberFormatException exception) {
                valid = false;
                return null;
            }
        }
    }

    private static boolean equivalent(TreeNode first, TreeNode second) {
        if (first == null || second == null) {
            return first == second;
        }
        return first.value == second.value
                && equivalent(first.left, second.left)
                && equivalent(first.right, second.right);
    }

    public static void main(String[] args) {
        TreeNode root = new TreeNode(1,
                new TreeNode(2),
                new TreeNode(3,
                        new TreeNode(4),
                        null));
        String encoded = serialize(root);
        if (!"1;2;N;N;3;4;N;N;N;".equals(encoded)) {
            throw new AssertionError("Serialization mismatch");
        }
        if (!equivalent(root, deserialize(encoded))) {
            throw new AssertionError("Round-trip mismatch");
        }
        if (!"N;".equals(serialize(null))
                || !equivalent(null, deserialize("N;"))
                || deserialize(null) != null
                || deserialize("1;N;") != null
                || deserialize("2147483648;N;N;") != null
                || deserialize("1;x;N;N;") != null
                || deserialize("1;N;N;junk") != null) {
            throw new AssertionError("Null or malformed serialization mismatch");
        }

        TreeNode negatives = new TreeNode(-10,
                new TreeNode(Integer.MIN_VALUE),
                new TreeNode(Integer.MAX_VALUE));
        if (!equivalent(negatives, deserialize(serialize(negatives)))) {
            throw new AssertionError("Negative and extreme-value mismatch");
        }

        System.out.println("Serialized: " + encoded);
        System.out.println("Round trip, null, malformed, negative, and integer-edge cases passed");
    }
}
