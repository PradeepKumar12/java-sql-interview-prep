package java8.corejava;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/*
 * Problem: Calculate payroll polymorphically through a common Payable contract.
 * Approach: Validate immutable identity in an abstract Employee, and let subclasses calculate pay.
 * Time: O(n) for n payable employees.
 * Space: O(1) auxiliary space during aggregation.
 */
public class P030_PolymorphicPayrollModel {
    public interface Payable {
        BigDecimal calculateMonthlyPay();
    }

    public static abstract class Employee implements Payable {
        private final String employeeId;
        private final String name;

        protected Employee(String employeeId, String name) {
            this.employeeId = requireText(employeeId, "Employee id");
            this.name = requireText(name, "Employee name");
        }

        private static String requireText(String value, String label) {
            if (value == null || value.trim().isEmpty()) {
                throw new IllegalArgumentException(label + " must not be blank");
            }
            return value.trim();
        }

        public final String getEmployeeId() {
            return employeeId;
        }

        public final String getName() {
            return name;
        }
    }

    public static final class SalariedEmployee extends Employee {
        private final BigDecimal monthlySalary;

        public SalariedEmployee(String employeeId, String name, BigDecimal monthlySalary) {
            super(employeeId, name);
            if (monthlySalary == null || monthlySalary.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Monthly salary must not be null or negative");
            }
            this.monthlySalary = monthlySalary.setScale(2, RoundingMode.HALF_UP);
        }

        @Override
        public BigDecimal calculateMonthlyPay() {
            return monthlySalary;
        }
    }

    public static final class HourlyEmployee extends Employee {
        private final BigDecimal hourlyRate;
        private final BigDecimal hours;

        public HourlyEmployee(String employeeId, String name,
                              BigDecimal hourlyRate, BigDecimal hours) {
            super(employeeId, name);
            if (hourlyRate == null || hourlyRate.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Hourly rate must not be null or negative");
            }
            if (hours == null || hours.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Hours must not be null or negative");
            }
            this.hourlyRate = hourlyRate.setScale(2, RoundingMode.HALF_UP);
            this.hours = hours.setScale(2, RoundingMode.HALF_UP);
        }

        @Override
        public BigDecimal calculateMonthlyPay() {
            return hourlyRate.multiply(hours).setScale(2, RoundingMode.HALF_UP);
        }
    }

    public static BigDecimal calculatePayroll(List<? extends Payable> employees) {
        if (employees == null) {
            throw new IllegalArgumentException("Payroll list must not be null");
        }
        BigDecimal total = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        for (Payable employee : employees) {
            if (employee == null) {
                throw new IllegalArgumentException("Payroll entries must not be null");
            }
            total = total.add(employee.calculateMonthlyPay()).setScale(2, RoundingMode.HALF_UP);
        }
        return total;
    }

    private static void expectInvalid(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected invalid payroll input");
        } catch (IllegalArgumentException expected) {
            // Constructor or boundary validation rejected the bad value.
        }
    }

    public static void main(String[] args) {
        SalariedEmployee salaried =
                new SalariedEmployee("EMP-1", "Asha", new BigDecimal("5000.00"));
        HourlyEmployee hourly =
                new HourlyEmployee("EMP-2", "Ravi", new BigDecimal("80.00"),
                        new BigDecimal("40"));
        BigDecimal payroll = calculatePayroll(Arrays.<Payable>asList(salaried, hourly));
        if (payroll.compareTo(new BigDecimal("8200.00")) != 0) {
            throw new AssertionError("Polymorphic payroll total was incorrect");
        }
        if (calculatePayroll(new ArrayList<Payable>())
                .compareTo(new BigDecimal("0.00")) != 0) {
            throw new AssertionError("Empty payroll must total 0.00");
        }
        if (new HourlyEmployee("EMP-3", "Zero",
                new BigDecimal("80"), new BigDecimal("0"))
                .calculateMonthlyPay().compareTo(new BigDecimal("0.00")) != 0) {
            throw new AssertionError("Zero hours must produce zero pay");
        }
        expectInvalid(new Runnable() {
            public void run() { new SalariedEmployee(" ", "Asha", BigDecimal.ONE); }
        });
        expectInvalid(new Runnable() {
            public void run() { new HourlyEmployee("EMP-4", "Ravi",
                    new BigDecimal("-1"), BigDecimal.ONE); }
        });
        expectInvalid(new Runnable() {
            public void run() { calculatePayroll(null); }
        });
        expectInvalid(new Runnable() {
            public void run() { calculatePayroll(Arrays.<Payable>asList((Payable) null)); }
        });

        System.out.println("Salaried=" + salaried.calculateMonthlyPay()
                + ", Hourly=" + hourly.calculateMonthlyPay());
        System.out.println("Monthly payroll=" + payroll);
        System.out.println("Polymorphic dispatch, exact decimal arithmetic, and validation passed");
    }
}
