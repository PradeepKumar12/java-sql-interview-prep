package java8.collections;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/*
 * Problem: Implement a correct immutable key for hash-based collections.
 * Approach: Derive equals and hashCode from the same final id and region fields.
 * Time: O(1) expected lookup; O(n) in a collision-heavy map. Space: O(n) for n keys.
 */
public final class P134_EqualsAndHashCode {
    private P134_EqualsAndHashCode() {
    }

    public static void main(String[] args) {
        Map<EmployeeKey, String> employeeValues = new HashMap<EmployeeKey, String>();
        EmployeeKey storedKey = new EmployeeKey(101, "IN");
        employeeValues.put(storedKey, "Expected employee");

        EmployeeKey equalLookupKey = new EmployeeKey(101, "IN");
        System.out.println("Equal key lookup: " + employeeValues.get(equalLookupKey));
        System.out.println("Equal keys have equal hashes: "
                + (storedKey.hashCode() == equalLookupKey.hashCode()));
        System.out.println("Null region keys compare equal: "
                + new EmployeeKey(102, null).equals(new EmployeeKey(102, null)));
        System.out.println("Different class comparison: " + storedKey.equals("101-IN"));

        EmployeeKey collisionOne = new EmployeeKey(7, "Aa");
        EmployeeKey collisionTwo = new EmployeeKey(7, "BB");
        employeeValues.put(collisionOne, "First colliding key");
        employeeValues.put(collisionTwo, "Second colliding key");
        System.out.println("Aa/BB collision hashes equal: "
                + (collisionOne.hashCode() == collisionTwo.hashCode()));
        System.out.println("Colliding keys remain unequal: " + !collisionOne.equals(collisionTwo));
        System.out.println("Both collision entries remain distinct: "
                + employeeValues.size() + " map entries");
    }

    private static final class EmployeeKey {
        private final int employeeId;
        private final String region;

        private EmployeeKey(int employeeId, String region) {
            this.employeeId = employeeId;
            this.region = region;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }
            if (!(object instanceof EmployeeKey)) {
                return false;
            }
            EmployeeKey that = (EmployeeKey) object;
            return employeeId == that.employeeId && Objects.equals(region, that.region);
        }

        @Override
        public int hashCode() {
            return Objects.hash(employeeId, region);
        }
    }
}
