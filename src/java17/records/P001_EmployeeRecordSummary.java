// Problem: Build a validated, normalized employee record summary.
// Approach: Normalize and validate components in a record compact constructor; demonstrate generated equality.
// Time: O(1) per employee. Space: O(1) auxiliary per employee.
package java17.records;

/**
 * Demonstrates Java 17 records and compact-constructor validation.
 */
public class P001_EmployeeRecordSummary {

    public static record EmployeeRecord(String id, String name, String department) {
        public EmployeeRecord {
            if (id == null || id.trim().isEmpty()) {
                throw new IllegalArgumentException("id must not be blank");
            }
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("name must not be blank");
            }
            if (department == null || department.trim().isEmpty()) {
                throw new IllegalArgumentException("department must not be blank");
            }
            id = id.trim();
            name = name.trim();
            department = department.trim();
        }

        public String summary() {
            return id + " | " + name + " | " + department;
        }
    }

    private static void expectIllegalArgument(Runnable operation) {
        try {
            operation.run();
            throw new AssertionError("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // Validation behavior is part of the record contract.
        }
    }

    public static void main(String[] args) {
        EmployeeRecord alice = new EmployeeRecord("E-100", "  Alice  ", "  Engineering ");
        EmployeeRecord bob = new EmployeeRecord("E-101", "Bob", "Finance");
        EmployeeRecord duplicateAlice = new EmployeeRecord("E-100", "Alice", "Engineering");

        System.out.println(alice.summary());
        System.out.println(bob.summary());
        System.out.println("Equal employee records: " + alice.equals(duplicateAlice));

        expectIllegalArgument(() -> new EmployeeRecord(null, "Alice", "Engineering"));
        expectIllegalArgument(() -> new EmployeeRecord("E-102", " ", "Engineering"));
        expectIllegalArgument(() -> new EmployeeRecord("E-103", "Carol", ""));
    }
}
