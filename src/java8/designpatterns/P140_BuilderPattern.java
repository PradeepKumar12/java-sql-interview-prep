package java8.designpatterns;

/*
 * Problem: Build immutable employee loan applications with complete validation.
 * Approach: Nested mutable Builder stores state and build validates, copies, and constructs the immutable value.
 * Time: O(1) construction.
 * Space: O(1) builder and value state.
 */
public final class P140_BuilderPattern {
    private P140_BuilderPattern() {
    }

    public static final class LoanApplication {
        private final String applicationId;
        private final String customerName;
        private final String department;
        private final double amount;
        private final boolean active;

        private LoanApplication(String applicationId, String customerName, String department,
                                double amount, boolean active) {
            this.applicationId = applicationId;
            this.customerName = customerName;
            this.department = department;
            this.amount = amount;
            this.active = active;
        }

        public String getApplicationId() { return applicationId; }
        public String getCustomerName() { return customerName; }
        public String getDepartment() { return department; }
        public double getAmount() { return amount; }
        public boolean isActive() { return active; }

        @Override
        public String toString() {
            return "LoanApplication{id=" + applicationId
                    + ", customer=" + customerName
                    + ", department=" + department
                    + ", amount=" + amount
                    + ", active=" + active + "}";
        }
    }

    public static final class Builder {
        private String applicationId;
        private String customerName;
        private String department;
        private double amount;
        private boolean active;

        public Builder applicationId(String applicationId) {
            this.applicationId = applicationId;
            return this;
        }

        public Builder customerName(String customerName) {
            this.customerName = customerName;
            return this;
        }

        public Builder department(String department) {
            this.department = department;
            return this;
        }

        public Builder amount(double amount) {
            this.amount = amount;
            return this;
        }

        public Builder active(boolean active) {
            this.active = active;
            return this;
        }

        public LoanApplication build() {
            if (applicationId == null || applicationId.trim().isEmpty()) {
                throw new IllegalArgumentException("applicationId must not be blank");
            }
            if (customerName == null || customerName.trim().isEmpty()) {
                throw new IllegalArgumentException("customerName must not be blank");
            }
            if (department != null && department.trim().isEmpty()) {
                throw new IllegalArgumentException("department must not be blank when supplied");
            }
            if (!Double.isFinite(amount) || amount <= 0.0) {
                throw new IllegalArgumentException("amount must be finite and greater than zero");
            }
            return new LoanApplication(applicationId.trim(), customerName.trim(),
                    department == null ? null : department.trim(), amount, active);
        }
    }

    private static void printRejected(String label, Builder builder) {
        try {
            builder.build();
            System.out.println(label + ": unexpectedly accepted");
        } catch (IllegalArgumentException exception) {
            System.out.println(label + ": " + exception.getMessage());
        }
    }

    public static void main(String[] args) {
        LoanApplication application = new Builder()
                .applicationId("APP-101")
                .customerName("Ravi")
                .department("Engineering")
                .amount(50000.0)
                .active(true)
                .build();
        System.out.println("Valid application: " + application);

        printRejected("Blank ID",
                new Builder().applicationId(" ").customerName("Ravi").amount(50000.0));
        printRejected("Negative amount",
                new Builder().applicationId("APP-102").customerName("Anita").amount(-1.0));
        printRejected("Missing customer",
                new Builder().applicationId("APP-103").amount(1000.0));
    }
}
