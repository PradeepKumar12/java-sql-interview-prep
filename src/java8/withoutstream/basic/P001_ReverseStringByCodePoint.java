package java8.withoutstream.basic;

/*
 * Problem: Reverse a Java String by Unicode code point without splitting surrogate pairs.
 * Approach: Traverse backward with codePointBefore and appendCodePoint.
 * Time: O(n) for a UTF-16 string of length n.
 * Space: O(n) for the reversed StringBuilder.
 */
public class P001_ReverseStringByCodePoint {

    public static String reverseByCodePoint(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Input must not be null");
        }

        StringBuilder reversed = new StringBuilder(input.length());
        int offset = input.length();
        while (offset > 0) {
            int codePoint = input.codePointBefore(offset);
            reversed.appendCodePoint(codePoint);
            offset -= Character.charCount(codePoint);
        }
        return reversed.toString();
    }

    private static void verify(String input, String expected) {
        String actual = reverseByCodePoint(input);
        if (!expected.equals(actual)) {
            throw new AssertionError("For " + input + ", expected " + expected + " but got " + actual);
        }
    }

    public static void main(String[] args) {
        verify("Java", "avaJ");
        verify("A\uD83D\uDE00B", "B\uD83D\uDE00A");
        verify("", "");
        verify("\uD83D\uDE00", "\uD83D\uDE00");
        verify("A\u0301", "\u0301A");

        try {
            reverseByCodePoint(null);
            throw new AssertionError("Null input should be rejected");
        } catch (IllegalArgumentException expected) {
            // Explicit null validation is verified.
        }

        System.out.println("Java: " + reverseByCodePoint("Java"));
        System.out.println("A<surrogate-pair>B: " + reverseByCodePoint("A\uD83D\uDE00B"));
        System.out.println("Edge case: null rejected; empty and supplementary characters preserved");
    }
}
