package java8.withoutstream.basic;

/*
 * Problem: Compute the GCD of two non-negative integers using Euclid's algorithm.
 * Approach: Repeatedly replace (a, b) with (b, a % b) until b is zero.
 * Time: O(log(min(a, b))).
 * Space: O(1).
 */
public class P004_GreatestCommonDivisor {

    public static int gcd(int first, int second) {
        if (first < 0 || second < 0) {
            throw new IllegalArgumentException("Both integers must be non-negative");
        }

        while (second != 0) {
            int remainder = first % second;
            first = second;
            second = remainder;
        }
        return first;
    }

    private static void verify(int first, int second, int expected) {
        int actual = gcd(first, second);
        if (actual != expected) {
            throw new AssertionError("gcd(" + first + ", " + second + ") expected "
                    + expected + " but got " + actual);
        }
    }

    public static void main(String[] args) {
        verify(54, 24, 6);
        verify(0, 12, 12);
        verify(12, 0, 12);
        verify(0, 0, 0);
        verify(18, 18, 18);

        try {
            gcd(-1, 5);
            throw new AssertionError("Negative input should be rejected");
        } catch (IllegalArgumentException expected) {
            // Explicit negative-input validation is verified.
        }

        System.out.println("gcd(54, 24): " + gcd(54, 24));
        System.out.println("gcd(0, 0): " + gcd(0, 0));
        System.out.println("Edge cases: one zero, both zero, and negative rejection");
    }
}
