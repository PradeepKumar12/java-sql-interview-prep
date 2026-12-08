package java8.methodreference;

import java.util.Locale;
import java.util.function.BinaryOperator;
import java.util.function.Function;

/*
 * Problem: Demonstrate static method references with compatible functional interfaces.
 * Approach: Bind Math.max and a formatter to BinaryOperator and Function target types.
 * Time: O(1) per operation; space: O(1).
 */
public class P037_StaticReference {
    private P037_StaticReference() {
    }

    private static String formatName(String name) {
        return name == null ? "<null>" : name.toUpperCase(Locale.ROOT);
    }

    public static void main(String[] args) {
        BinaryOperator<Integer> maximum = Math::max;
        Function<String, String> formatter = P037_StaticReference::formatName;

        System.out.println("Maximum of 12 and 30: " + maximum.apply(12, 30));
        System.out.println("Formatted name: " + formatter.apply("ravi"));
        System.out.println("Null name: " + formatter.apply(null));
    }
}
