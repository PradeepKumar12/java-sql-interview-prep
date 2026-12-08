package java8.withoutstream.intermediate;

import java.math.BigInteger;

/*
 * Problem: Calculate (base^exponent) modulo modulus.
 * Approach: Normalize the base, then use binary exponentiation with BigInteger modular multiplication.
 * Time: O(log exponent) modular arithmetic steps.
 * Space: O(1) auxiliary state.
 */
public class P106_ModularExponentiation {
    public static long modularExponentiation(long base, long exponent, long modulus) {
        if (modulus <= 0) {
            throw new IllegalArgumentException("Modulus must be positive");
        }
        if (exponent < 0) {
            throw new IllegalArgumentException("Exponent must be non-negative");
        }
        if (modulus == 1) {
            return 0;
        }

        BigInteger mod = BigInteger.valueOf(modulus);
        BigInteger result = BigInteger.ONE;
        BigInteger squared = BigInteger.valueOf(base).mod(mod);
        BigInteger exp = BigInteger.valueOf(exponent);
        BigInteger exponentTwo = BigInteger.valueOf(2);

        while (exp.compareTo(BigInteger.ZERO) > 0) {
            if (exp.testBit(0)) {
                result = result.multiply(squared).mod(mod);
            }
            squared = squared.multiply(squared).mod(mod);
            exp = exp.divide(exponentTwo);
        }
        return result.longValue();
    }

    private static void verify(long base, long exponent, long modulus, long expected) {
        long actual = modularExponentiation(base, exponent, modulus);
        if (actual != expected) {
            throw new AssertionError("Expected " + expected + " but got " + actual);
        }
    }

    public static void main(String[] args) {
        verify(2, 10, 1000, 24);
        verify(0, 0, 7, 1);
        verify(-2, 5, 1000, 968);
        verify(123456789, 987654321, 1000000007L, 652541198L);
        verify(Long.MAX_VALUE, Long.MAX_VALUE, 1, 0);
        verify(5, 0, 13, 1);
        verify(13, 100, 13, 0);

        try {
            modularExponentiation(2, 3, 0);
            throw new AssertionError("Modulus zero should be rejected");
        } catch (IllegalArgumentException expected) {
            // Boundary validation.
        }
        try {
            modularExponentiation(2, -1, 10);
            throw new AssertionError("Negative exponent should be rejected");
        } catch (IllegalArgumentException expected) {
            // Boundary validation.
        }

        System.out.println("(2^10) mod 1000 = " + modularExponentiation(2, 10, 1000));
        System.out.println("Negative base, exponent zero, modulus one, large values, and invalid input cases passed");
    }
}
