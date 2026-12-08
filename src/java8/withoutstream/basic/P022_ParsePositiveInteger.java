package java8.withoutstream.basic;

/*
 * Problem: Parse a positive integer with explicit, documented validation failures.
 * Approach: Reject null/blank/sign/non-digit input, then use Integer.parseInt and validate > 0.
 * Time: O(n) in input length.
 * Space: O(n) for the trimmed string.
 */
public class P022_ParsePositiveInteger {
    public static int parsePositiveInteger(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Input must not be null");
        }
        String trimmed = input.trim();
        if (trimmed.length() == 0) {
            throw new IllegalArgumentException("Input must not be blank");
        }
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (c < '0' || c > '9') {
                throw new IllegalArgumentException("Input must contain digits only");
            }
        }
        try {
            int value = Integer.parseInt(trimmed);
            if (value <= 0) {
                throw new IllegalArgumentException("Input must be a positive integer");
            }
            return value;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Input is outside the integer range", exception);
        }
    }

    private static void verifyFailure(String input) {
        try {
            parsePositiveInteger(input);
            throw new AssertionError("Expected validation failure for: " + input);
        } catch (IllegalArgumentException expected) {
            // Expected explicit failure.
        }
    }

    public static void main(String[] args) {
        if (parsePositiveInteger("42") != 42) {
            throw new AssertionError("Valid input parse failed");
        }
        if (parsePositiveInteger(" 7 ") != 7) {
            throw new AssertionError("Trimmed input parse failed");
        }
        verifyFailure(null);
        verifyFailure("");
        verifyFailure("   ");
        verifyFailure("0");
        verifyFailure("-12");
        verifyFailure("+12");
        verifyFailure("12x");
        verifyFailure("2147483648");

        System.out.println("Parsed \"42\": " + parsePositiveInteger("42"));
        System.out.println("Null, blank, zero, sign, non-digit, and overflow failures passed");
    }
}
