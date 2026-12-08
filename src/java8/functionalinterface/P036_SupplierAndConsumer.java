package java8.functionalinterface;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/*
 * Problem: Demonstrate Supplier and Consumer without using streams.
 * Approach: Supply values on demand and pass them to consumers that print
 *           or copy values into a separate result list.
 * Time: O(n) for n consumed values; space: O(n) for the copied output.
 */
public class P036_SupplierAndConsumer {
    private P036_SupplierAndConsumer() {
    }

    private static List<String> copySuppliedValues(Supplier<List<String>> supplier) {
        List<String> copy = new ArrayList<String>();
        if (supplier == null) {
            return copy;
        }

        List<String> suppliedValues = supplier.get();
        if (suppliedValues != null) {
            Consumer<String> collector = copy::add;
            for (String value : suppliedValues) {
                collector.accept(value);
            }
        }
        return copy;
    }

    public static void main(String[] args) {
        Supplier<String> employeeNameSupplier = () -> "Ravi";
        Consumer<String> printer = name ->
                System.out.println("Employee: " + (name == null ? "<null>" : name));
        List<String> collectedNames = new ArrayList<String>();
        Consumer<String> collector = collectedNames::add;

        String suppliedName = employeeNameSupplier.get();
        printer.andThen(collector).accept(suppliedName);

        List<String> copiedValues = copySuppliedValues(
                () -> Arrays.asList("Ravi", "Anita"));
        List<String> emptyValues = copySuppliedValues(
                Collections::<String>emptyList);
        List<String> nullValues = copySuppliedValues(() -> null);
        List<String> noSupplierValues = copySuppliedValues(null);

        Supplier<String> nullNameSupplier = () -> null;
        printer.accept(nullNameSupplier.get());

        System.out.println("Collected supplied name: " + collectedNames);
        System.out.println("Copied supplied values: " + copiedValues);
        System.out.println("Null and empty supplier results handled: "
                + (emptyValues.isEmpty() && nullValues.isEmpty()
                && noSupplierValues.isEmpty()));
    }
}
