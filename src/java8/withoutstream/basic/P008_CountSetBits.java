package java8.withoutstream.basic;

/*
 * Problem: Count set bits in a 32-bit integer.
 * Approach: Repeatedly clear the least-significant set bit with value & (value - 1).
 * Time: O(k), where k is the number of set bits (O(32) maximum).
 * Space: O(1).
 */
public class P008_CountSetBits {

    public static int countSetBits(int value) {
        int count = 0;
        while (value != 0) {
            value &= value - 1;
            count++;
        }
        return count;
    }

    private static void verify(int value, int expected) {
        int actual = countSetBits(value);
        if (actual != expected) {
            throw new AssertionError("For " + value + ", expected " + expected
                    + " but got " + actual);
        }
    }

    public static void main(String[] args) {
        verify(11, 3);
        verify(0, 0);
        verify(1, 1);
        verify(-1, 32);
        verify(Integer.MIN_VALUE, 1);
        verify(0x55555555, 16);

        System.out.println("countSetBits(11): " + countSetBits(11));
        System.out.println("countSetBits(-1): " + countSetBits(-1));
        System.out.println("Edge cases: zero, one-bit, negative, and all-bits-set");
    }
}
