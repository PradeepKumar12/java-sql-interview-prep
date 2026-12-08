package java8.withoutstream.advanced;

/*
 * Problem: Find the maximum XOR of two distinct array positions.
 * Approach: Store 31-bit non-negative values in a binary trie and greedily
 *           choose the opposite bit from the most-significant position down.
 * Time: O(n * 31), effectively O(n).
 * Space: O(n * 31), effectively O(n) because n values share trie prefixes.
 */
public class P212_MaximumXORPair {
    private static final int MAX_BIT = 30;

    private static final class TrieNode {
        private final TrieNode[] children = new TrieNode[2];
    }

    public static int maximumXOR(int[] values) {
        if (values == null || values.length < 2) {
            return -1;
        }
        for (int value : values) {
            if (value < 0) {
                return -1;
            }
        }

        TrieNode root = new TrieNode();
        for (int value : values) {
            insert(root, value);
        }

        int maximum = 0;
        for (int value : values) {
            maximum = Math.max(maximum, findMaximumXOR(root, value));
        }
        return maximum;
    }

    private static void insert(TrieNode root, int value) {
        TrieNode node = root;
        for (int bit = MAX_BIT; bit >= 0; bit--) {
            int branch = (value >>> bit) & 1;
            if (node.children[branch] == null) {
                node.children[branch] = new TrieNode();
            }
            node = node.children[branch];
        }
    }

    private static int findMaximumXOR(TrieNode root, int value) {
        TrieNode node = root;
        int result = 0;
        for (int bit = MAX_BIT; bit >= 0; bit--) {
            int required = 1 - ((value >>> bit) & 1);
            if (node.children[required] != null) {
                result |= 1 << bit;
                node = node.children[required];
            } else {
                node = node.children[1 - required];
            }
        }
        return result;
    }

    public static void main(String[] args) {
        int[] sample = {3, 10, 5, 25, 2, 8};
        int[] duplicates = {7, 7};
        int[] zero = {0, 0};
        int[] maximum = {Integer.MAX_VALUE, 0};

        if (maximumXOR(sample) != 28
                || maximumXOR(duplicates) != 0
                || maximumXOR(zero) != 0
                || maximumXOR(maximum) != Integer.MAX_VALUE
                || maximumXOR(null) != -1
                || maximumXOR(new int[]{}) != -1
                || maximumXOR(new int[]{5}) != -1
                || maximumXOR(new int[]{-1, 2}) != -1) {
            throw new AssertionError("Maximum XOR validation mismatch");
        }

        System.out.println("Maximum XOR of [3,10,5,25,2,8]: "
                + maximumXOR(sample));
        System.out.println("Duplicate, zero, Integer.MAX_VALUE, null, and negative cases passed");
    }
}
