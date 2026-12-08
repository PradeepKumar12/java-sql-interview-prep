package java8.withoutstream.basic;

/*
 * Problem: Recursively sum all integers from zero through n.
 * Approach: Base case n == 0; otherwise n + recursiveSum(n - 1).
 * Time: O(n).
 * Space: O(n) call-stack space.
 */
public class P005_RecursiveSum {

    public static long recursiveSum(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n must be non-negative");
        }
        if (n == 0) {
            return 0L;
        }
        return (long) n + recursiveSum(n - 1);
    }

    private static void verify(int input, long expected) {
        long actual = recursiveSum(input);
        if (actual != expected) {
            throw new AssertionError("For n=" + input + ", expected " + expected
                    + " but got " + actual);
        }
    }

    public static void main(String[] args) {
        verify(4, 10L);
        verify(0, 0L);
        verify(1, 1L);
        verify(100, 5050L);

        try {
            recursiveSum(-1);
            throw new AssertionError("Negative input should be rejected");
        } catch (IllegalArgumentException expected) {
            // Explicit negative-input validation is verified.
        }

        System.out.println("recursiveSum(4): " + recursiveSum(4));
        System.out.println("recursiveSum(0): " + recursiveSum(0));
        System.out.println("Edge cases: zero, positive input, and negative rejection");
    }
}
