package java8.methodreference;

import java.util.function.Consumer;
import java.util.function.Function;

/*
 * Problem: Demonstrate bound and unbound instance method references.
 * Approach: Bind a Printer instance and use String::trim with the receiver
 *           supplied as the Function argument; wrap the unbound reference
 *           to handle null input explicitly.
 * Time: O(1) per operation; space: O(1).
 */
public class P038_InstanceReference {
    private P038_InstanceReference() {
    }

    private static final class Printer {
        private void print(String value) {
            System.out.println("Processed: " + value);
        }
    }

    public static void main(String[] args) {
        Printer printer = new Printer();
        Consumer<String> boundPrinter = printer::print;
        Function<String, String> unboundTrim = String::trim;
        Function<String, String> nullSafeTrim =
                value -> value == null ? null : unboundTrim.apply(value);

        boundPrinter.accept("Ravi");
        System.out.println("Trimmed value: " + unboundTrim.apply("  Ravi "));
        System.out.println("Null-safe trimmed value for null: "
                + nullSafeTrim.apply(null));
    }
}
