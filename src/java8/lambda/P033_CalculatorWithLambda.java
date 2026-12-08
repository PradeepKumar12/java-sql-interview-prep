package java8.lambda;

/*
 * Problem: Select and apply a lambda-backed binary calculator operation.
 * Approach: Map each operation enum to a BinaryOperation and validate operands/results.
 * Time: O(1) per calculation; space: O(1).
 */
public class P033_CalculatorWithLambda {
    @FunctionalInterface
    private interface BinaryOperation {
        double apply(double left, double right);
    }

    private enum Operation {
        ADD((left, right) -> left + right),
        SUBTRACT((left, right) -> left - right),
        MULTIPLY((left, right) -> left * right),
        DIVIDE((left, right) -> {
            if (right == 0.0) {
                throw new ArithmeticException("division by zero");
            }
            return left / right;
        });

        private final BinaryOperation calculation;

        Operation(BinaryOperation calculation) {
            this.calculation = calculation;
        }
    }

    private P033_CalculatorWithLambda() {
    }

    private static double calculate(double left, double right, Operation operation) {
        if (!isFinite(left) || !isFinite(right)) {
            throw new IllegalArgumentException("Operands must be finite numbers");
        }
        if (operation == null) {
            throw new IllegalArgumentException("Operation is required");
        }
        double result = operation.calculation.apply(left, right);
        if (!isFinite(result)) {
            throw new ArithmeticException("The result is not finite");
        }
        return result;
    }

    private static boolean isFinite(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }

    public static void main(String[] args) {
        System.out.println("12 / 4 = " + calculate(12, 4, Operation.DIVIDE));
        System.out.println("10 * 3 = " + calculate(10, 3, Operation.MULTIPLY));
        System.out.println("-8 + 3 = " + calculate(-8, 3, Operation.ADD));
        System.out.println("5 - 5 = " + calculate(5, 5, Operation.SUBTRACT));

        try {
            calculate(12, 0, Operation.DIVIDE);
            throw new AssertionError("Division by zero should be rejected");
        } catch (ArithmeticException expected) {
            System.out.println("Division by zero: " + expected.getMessage());
        }
        try {
            calculate(Double.POSITIVE_INFINITY, 1, Operation.ADD);
            throw new AssertionError("Non-finite operands should be rejected");
        } catch (IllegalArgumentException expected) {
            System.out.println("Non-finite operand: " + expected.getMessage());
        }
    }
}
