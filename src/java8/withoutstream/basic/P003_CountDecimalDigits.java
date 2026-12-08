package java8.withoutstream.basic;

/*
 * Problem: Count decimal digits of a long without string conversion.
 * Approach: Repeated division, with a special safe count for Long.MIN_VALUE.
 * Time: O(d), where d is the number of decimal digits.
 * Space: O(1).
 */
public class P003_CountDecimalDigits {

    public static int countDecimalDigits(long value) {
        if (value == Long.MIN_VALUE) {
            return 19;
        }

        if (value < 0) {
            value = -value;
        }

        int digits = 1;
        while (value >= 10) {
            value /= 10;
            digits++;
        }
        return digits;
    }

    private static void verify(long input, int expected) {
        int actual = countDecimalDigits(input);
        if (actual != expected) {
            throw new AssertionError("For " + input + ", expected " + expected
                    + " but got " + actual);
        }
    }

    public static void main(String[] args) {
        verify(-8042L, 4);
        verify(0L, 1);
        verify(-17L, 2);
        verify(Long.MIN_VALUE, 19);
        verify(Long.MAX_VALUE, 19);

        System.out.println("-8042: " + countDecimalDigits(-8042L));
        System.out.println("0: " + countDecimalDigits(0L));
        System.out.println("Long.MIN_VALUE: " + countDecimalDigits(Long.MIN_VALUE));
        System.out.println("Edge cases: non-string numeric division and sign-safe handling");
    }
}
