package java8.withoutstream.advanced;

/*
 * Problem: Parse and evaluate integer arithmetic with parentheses and precedence.
 * Approach: Recursive descent grammar: expression -> term ((+|-) term)*,
 *           term -> primary ((* ) primary)*, primary -> number | (expression).
 *           Arithmetic and integer parsing perform overflow checks.
 * Time: O(n).
 * Space: O(n) for recursive parsing stack.
 */
public class P211_ArithmeticExpressionParser {
    public static final class EvaluationResult {
        private final boolean valid;
        private final int value;
        private final String error;

        private EvaluationResult(boolean valid, int value, String error) {
            this.valid = valid;
            this.value = value;
            this.error = error;
        }

        public static EvaluationResult success(int value) {
            return new EvaluationResult(true, value, "");
        }

        public static EvaluationResult failure(String error) {
            return new EvaluationResult(false, 0, error);
        }

        public boolean isValid() {
            return valid;
        }

        public int getValue() {
            return value;
        }

        public String getError() {
            return error;
        }
    }

    public static EvaluationResult evaluate(String expression) {
        if (expression == null) {
            return EvaluationResult.failure("Expression is null");
        }
        Parser parser = new Parser(expression);
        return parser.parse();
    }

    private static final class Parser {
        private final String expression;
        private int position;

        Parser(String expression) {
            this.expression = expression;
        }

        EvaluationResult parse() {
            skipWhitespace();
            if (position == expression.length()) {
                return EvaluationResult.failure("Expression is empty");
            }
            try {
                int value = parseExpression();
                skipWhitespace();
                if (position != expression.length()) {
                    return EvaluationResult.failure(
                            "Unexpected character at position " + position);
                }
                return EvaluationResult.success(value);
            } catch (ParseException exception) {
                return EvaluationResult.failure(exception.getMessage());
            }
        }

        private int parseExpression() throws ParseException {
            int value = parseTerm();
            while (true) {
                skipWhitespace();
                if (match('+')) {
                    int right = parseTerm();
                    value = checkedAdd(value, right);
                } else if (match('-')) {
                    int right = parseTerm();
                    value = checkedSubtract(value, right);
                } else {
                    return value;
                }
            }
        }

        private int parseTerm() throws ParseException {
            int value = parsePrimary();
            while (true) {
                skipWhitespace();
                if (match('*')) {
                    int right = parsePrimary();
                    value = checkedMultiply(value, right);
                } else {
                    return value;
                }
            }
        }

        private int parsePrimary() throws ParseException {
            skipWhitespace();
            if (position >= expression.length()) {
                throw new ParseException("Missing operand at position " + position);
            }
            if (match('(')) {
                int value = parseExpression();
                skipWhitespace();
                if (!match(')')) {
                    throw new ParseException(
                            "Missing closing parenthesis at position " + position);
                }
                return value;
            }
            if (expression.charAt(position) >= '0'
                    && expression.charAt(position) <= '9') {
                return parseNumber();
            }
            if (expression.charAt(position) == ')') {
                throw new ParseException("Unexpected closing parenthesis");
            }
            throw new ParseException(
                    "Unexpected character '" + expression.charAt(position)
                            + "' at position " + position);
        }

        private int parseNumber() throws ParseException {
            int start = position;
            long value = 0L;
            while (position < expression.length()) {
                char character = expression.charAt(position);
                if (character < '0' || character > '9') {
                    break;
                }
                value = value * 10L + (character - '0');
                if (value > Integer.MAX_VALUE) {
                    throw new ParseException(
                            "Integer overflow in literal at position " + start);
                }
                position++;
            }
            return (int) value;
        }

        private boolean match(char character) {
            if (position < expression.length()
                    && expression.charAt(position) == character) {
                position++;
                return true;
            }
            return false;
        }

        private void skipWhitespace() {
            while (position < expression.length()
                    && Character.isWhitespace(expression.charAt(position))) {
                position++;
            }
        }
    }

    private static int checkedAdd(int left, int right) throws ParseException {
        long result = (long) left + (long) right;
        if (result < Integer.MIN_VALUE || result > Integer.MAX_VALUE) {
            throw new ParseException("Integer overflow in addition");
        }
        return (int) result;
    }

    private static int checkedSubtract(int left, int right) throws ParseException {
        long result = (long) left - (long) right;
        if (result < Integer.MIN_VALUE || result > Integer.MAX_VALUE) {
            throw new ParseException("Integer overflow in subtraction");
        }
        return (int) result;
    }

    private static int checkedMultiply(int left, int right) throws ParseException {
        long result = (long) left * (long) right;
        if (result < Integer.MIN_VALUE || result > Integer.MAX_VALUE) {
            throw new ParseException("Integer overflow in multiplication");
        }
        return (int) result;
    }

    private static final class ParseException extends Exception {
        private static final long serialVersionUID = 1L;

        ParseException(String message) {
            super(message);
        }
    }

    public static void main(String[] args) {
        EvaluationResult sample =
                evaluate("2*(3+(4-1))*2");
        if (!sample.isValid() || sample.getValue() != 24
                || !evaluate("10-2*3").isValid()
                || evaluate("10-2*3").getValue() != 4
                || evaluate("((1))").getValue() != 1
                || evaluate(null).isValid()
                || evaluate("").isValid()
                || evaluate("1+").isValid()
                || evaluate("(1+2").isValid()
                || evaluate("1 2").isValid()
                || evaluate("-1").isValid()
                || evaluate("12/3").isValid()
                || evaluate("2147483647+1").isValid()
                || evaluate("2147483648").isValid()
                || evaluate("2147483647*2").isValid()) {
            throw new AssertionError("Arithmetic parser validation mismatch");
        }

        System.out.println("2*(3+(4-1))*2 = " + sample.getValue());
        System.out.println("10-2*3 = " + evaluate("10-2*3").getValue());
        System.out.println("Null, empty, malformed, unary, division, and overflow cases passed");
    }
}
