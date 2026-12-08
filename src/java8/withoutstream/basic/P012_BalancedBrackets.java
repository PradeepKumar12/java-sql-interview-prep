package java8.withoutstream.basic;

import java.util.ArrayDeque;
import java.util.Deque;

/*
 * Problem: Validate properly nested parentheses, square brackets, and braces.
 * Approach: Match each closing bracket against the most recent opening bracket.
 * Time: O(n).
 * Space: O(n) in the worst case.
 */
public class P012_BalancedBrackets {

    /**
     * Non-bracket characters are ignored; null input is considered invalid.
     */
    public static boolean isBalanced(String input) {
        if (input == null) {
            return false;
        }

        Deque<Character> openings = new ArrayDeque<Character>();
        for (int i = 0; i < input.length(); i++) {
            char character = input.charAt(i);
            if (character == '(' || character == '[' || character == '{') {
                openings.push(character);
            } else if (character == ')' || character == ']' || character == '}') {
                if (openings.isEmpty() || !matches(openings.pop(), character)) {
                    return false;
                }
            }
        }
        return openings.isEmpty();
    }

    private static boolean matches(char opening, char closing) {
        return (opening == '(' && closing == ')')
                || (opening == '[' && closing == ']')
                || (opening == '{' && closing == '}');
    }

    private static void verify(String input, boolean expected) {
        boolean actual = isBalanced(input);
        if (actual != expected) {
            throw new AssertionError("Input " + input + ": expected " + expected + " but got " + actual);
        }
    }

    public static void main(String[] args) {
        verify("{[()]}", true);
        verify("([)]", false);
        verify("", true);
        verify("(((", false);
        verify("]", false);
        verify("a + (b * [c])", true);
        verify("text without brackets", true);
        verify(null, false);

        System.out.println("isBalanced(\"{[()]}\"): " + isBalanced("{[()]}"));
        System.out.println("Edge cases: empty, unmatched, nested, null, and ignored non-brackets passed");
    }
}
