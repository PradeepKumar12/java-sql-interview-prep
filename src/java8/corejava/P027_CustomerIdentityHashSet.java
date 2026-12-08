package java8.corejava;

import java.util.HashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/*
 * Problem: Store unique customer identities in a HashSet using value equality.
 * Approach: Normalize immutable identity fields and derive equals/hashCode from the same fields.
 * Time: O(1) average for HashSet add, contains, and remove.
 * Space: O(n) for n stored identities.
 */
public class P027_CustomerIdentityHashSet {
    public static final class CustomerIdentity {
        private final String region;
        private final String customerId;

        public CustomerIdentity(String region, String customerId) {
            this.region = normalize(region, "region");
            this.customerId = normalize(customerId, "customer ID");
        }

        private static String normalize(String value, String fieldName) {
            if (value == null || value.trim().isEmpty()) {
                throw new IllegalArgumentException(fieldName + " must not be null or blank");
            }
            return value.trim().toUpperCase(Locale.ROOT);
        }

        public String getRegion() {
            return region;
        }

        public String getCustomerId() {
            return customerId;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof CustomerIdentity)) {
                return false;
            }
            CustomerIdentity that = (CustomerIdentity) other;
            return region.equals(that.region) && customerId.equals(that.customerId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(region, customerId);
        }

        @Override
        public String toString() {
            return region + "/" + customerId;
        }
    }

    private static void expectInvalid(String region, String customerId) {
        try {
            new CustomerIdentity(region, customerId);
            throw new AssertionError("Expected invalid customer identity");
        } catch (IllegalArgumentException expected) {
            // Invalid identity fields are rejected before the value enters the set.
        }
    }

    public static void main(String[] args) {
        Set<CustomerIdentity> customers = new HashSet<CustomerIdentity>();
        CustomerIdentity original = new CustomerIdentity("APAC", " CUST-42 ");
        CustomerIdentity duplicate = new CustomerIdentity(" apac ", "cust-42");
        CustomerIdentity anotherRegion = new CustomerIdentity("EMEA", "CUST-42");

        if (!customers.add(original) || customers.add(duplicate) || customers.size() != 1) {
            throw new AssertionError("Equal identities must be treated as duplicates");
        }
        if (!customers.add(anotherRegion) || customers.size() != 2
                || !customers.contains(new CustomerIdentity("APAC", "CUST-42"))
                || !customers.contains(anotherRegion)) {
            throw new AssertionError("Normalized lookup or distinct region failed");
        }
        if (!customers.remove(duplicate) || customers.contains(original)
                || !customers.contains(anotherRegion)) {
            throw new AssertionError("An equal but distinct instance must remove the stored identity");
        }
        if (customers.contains(null)) {
            throw new AssertionError("Null lookup must not match a customer");
        }

        expectInvalid(null, "CUST-1");
        expectInvalid(" ", "CUST-1");
        expectInvalid("APAC", null);
        expectInvalid("APAC", "\t");
        System.out.println("Normalized identity: " + original);
        System.out.println("Duplicate suppression, equal lookup/removal, region distinction, and invalid input checks passed");
    }
}
