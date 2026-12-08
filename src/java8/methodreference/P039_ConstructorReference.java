package java8.methodreference;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/*
 * Problem: Demonstrate constructor references and target-type overload resolution.
 * Approach: Use Function<String, EmployeeRecord> and Supplier<EmployeeRecord>
 *           to select the one-argument and no-argument constructors.
 * Time: O(n) for n names; space: O(n) for the created records.
 */
public class P039_ConstructorReference {
    private P039_ConstructorReference() {
    }

    private static final class EmployeeRecord {
        private final String name;

        private EmployeeRecord() {
            this("Unknown");
        }

        private EmployeeRecord(String name) {
            this.name = name == null ? "<unnamed>" : name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public static void main(String[] args) {
        Function<String, EmployeeRecord> namedEmployeeFactory = EmployeeRecord::new;
        Supplier<EmployeeRecord> defaultEmployeeFactory = EmployeeRecord::new;

        List<EmployeeRecord> employees = new ArrayList<EmployeeRecord>();
        for (String name : Arrays.asList("Ravi", "Anita")) {
            employees.add(namedEmployeeFactory.apply(name));
        }

        System.out.println("Created records: " + employees);
        System.out.println("Default record: " + defaultEmployeeFactory.get());
        System.out.println("Null-name record: " + namedEmployeeFactory.apply(null));
    }
}
