package java8.usingstream.advanced;

import common.data.EmployeeData;
import common.model.Department;
import common.model.Employee;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collector;

/*
 * Problem: Summarize count, sum, minimum, maximum, and average of valid employee salaries.
 * Approach: Collect finite salaries from non-null employees using an independent mutable
 *           accumulator; department data is irrelevant, BigDecimal preserves partial sums, and
 *           out-of-range totals map explicitly to signed infinity in the public double summary.
 * Time: O(n) for n employees.
 * Space: O(p) accumulator space for p parallel partitions, with constant state per accumulator.
 */
public final class P224_CustomCollectorUsingStream {
    private static final BigDecimal MAX_DOUBLE = BigDecimal.valueOf(Double.MAX_VALUE);
    private static final BigDecimal NEGATIVE_MAX_DOUBLE = MAX_DOUBLE.negate();

    private P224_CustomCollectorUsingStream() {
    }

    public static EmployeeSalarySummary summarize(List<Employee> employees) {
        if (employees == null || employees.isEmpty()) {
            return emptySummary();
        }

        return employees.stream()
                .collect(salarySummaryCollector());
    }

    private static Collector<Employee, ?, EmployeeSalarySummary> salarySummaryCollector() {
        return Collector.of(
                SalaryAccumulator::new,
                SalaryAccumulator::add,
                SalaryAccumulator::combine,
                SalaryAccumulator::finish);
    }

    private static EmployeeSalarySummary emptySummary() {
        return new EmployeeSalarySummary(0L, 0.0, 0.0, 0.0, 0.0);
    }

    private static double toDoubleWithInfinityOnOverflow(BigDecimal value) {
        // The public summary uses double: report signed infinity rather than silently overflowing.
        if (value.compareTo(MAX_DOUBLE) > 0) {
            return Double.POSITIVE_INFINITY;
        }
        if (value.compareTo(NEGATIVE_MAX_DOUBLE) < 0) {
            return Double.NEGATIVE_INFINITY;
        }
        return value.doubleValue();
    }

    private static boolean sameSummary(EmployeeSalarySummary first,
                                       EmployeeSalarySummary second) {
        return first.getCount() == second.getCount()
                && Double.compare(first.getSum(), second.getSum()) == 0
                && Double.compare(first.getMinimum(), second.getMinimum()) == 0
                && Double.compare(first.getMaximum(), second.getMaximum()) == 0
                && Double.compare(first.getAverage(), second.getAverage()) == 0;
    }

    private static final class SalaryAccumulator {
        private long count;
        private BigDecimal sum = BigDecimal.ZERO;
        private double minimum = Double.POSITIVE_INFINITY;
        private double maximum = Double.NEGATIVE_INFINITY;

        private void add(Employee employee) {
            // The common model stores salary as primitive double, so null salary is not representable.
            if (employee == null || !Double.isFinite(employee.getSalary())) {
                return;
            }

            double salary = employee.getSalary() == 0.0 ? 0.0 : employee.getSalary();
            count++;
            sum = sum.add(BigDecimal.valueOf(salary));
            minimum = Math.min(minimum, salary);
            maximum = Math.max(maximum, salary);
        }

        private SalaryAccumulator combine(SalaryAccumulator other) {
            count += other.count;
            sum = sum.add(other.sum);
            minimum = Math.min(minimum, other.minimum);
            maximum = Math.max(maximum, other.maximum);
            return this;
        }

        private EmployeeSalarySummary finish() {
            if (count == 0L) {
                return emptySummary();
            }

            double total = toDoubleWithInfinityOnOverflow(sum);
            double average = sum.divide(BigDecimal.valueOf(count), MathContext.DECIMAL128)
                    .doubleValue();
            return new EmployeeSalarySummary(count, total, minimum, maximum, average);
        }
    }

    /**
     * Immutable finished collector result; averages use DECIMAL128 before conversion to double.
     * A sum outside the finite double range is represented by signed infinity.
     */
    public static final class EmployeeSalarySummary {
        private final long count;
        private final double sum;
        private final double minimum;
        private final double maximum;
        private final double average;

        private EmployeeSalarySummary(long count, double sum, double minimum,
                                      double maximum, double average) {
            this.count = count;
            this.sum = sum;
            this.minimum = minimum;
            this.maximum = maximum;
            this.average = average;
        }

        public long getCount() {
            return count;
        }

        public double getSum() {
            return sum;
        }

        public double getMinimum() {
            return minimum;
        }

        public double getMaximum() {
            return maximum;
        }

        public double getAverage() {
            return average;
        }

        @Override
        public String toString() {
            return "EmployeeSalarySummary{count=" + count
                    + ", sum=" + sum
                    + ", minimum=" + minimum
                    + ", maximum=" + maximum
                    + ", average=" + average + '}';
        }
    }

    public static void main(String[] args) {
        List<Employee> employees = EmployeeData.getEmployees();
        EmployeeSalarySummary sequential = summarize(employees);
        EmployeeSalarySummary parallel = employees.parallelStream()
                .collect(salarySummaryCollector());

        System.out.println("Sequential summary: " + sequential);
        System.out.println("Parallel summary:   " + parallel);
        System.out.println("Sequential equals parallel: " + sameSummary(sequential, parallel));
        System.out.println("Empty input: " + summarize(Collections.<Employee>emptyList()));
        System.out.println("Null input: " + summarize(null));

        Department validDepartment = employees.get(0).getDepartment();
        List<Employee> edgeCaseRecords = new ArrayList<Employee>();
        edgeCaseRecords.add(null);
        edgeCaseRecords.add(new Employee(100, "NoDepartment", 30, "Other", null,
                1000.0, "Unknown", LocalDate.of(2020, 1, 1), true,
                Collections.<common.model.Project>emptyList()));
        edgeCaseRecords.add(new Employee(101, "BlankDepartment", 30, "Other",
                new Department(999, "  "), 2000.0, "Unknown",
                LocalDate.of(2020, 1, 1), true,
                Collections.<common.model.Project>emptyList()));
        edgeCaseRecords.add(new Employee(102, "NotANumber", 30, "Other", validDepartment,
                Double.NaN, "Unknown", LocalDate.of(2020, 1, 1), true,
                Collections.<common.model.Project>emptyList()));
        edgeCaseRecords.add(new Employee(103, "Infinite", 30, "Other", validDepartment,
                Double.POSITIVE_INFINITY, "Unknown", LocalDate.of(2020, 1, 1), true,
                Collections.<common.model.Project>emptyList()));
        EmployeeSalarySummary edgeCaseSequential = summarize(edgeCaseRecords);
        EmployeeSalarySummary edgeCaseParallel = edgeCaseRecords.parallelStream()
                .collect(salarySummaryCollector());
        boolean edgeCasesValid = edgeCaseSequential.getCount() == 2L
                && Double.compare(edgeCaseSequential.getSum(), 3000.0) == 0
                && Double.compare(edgeCaseSequential.getMinimum(), 1000.0) == 0
                && Double.compare(edgeCaseSequential.getMaximum(), 2000.0) == 0
                && Double.compare(edgeCaseSequential.getAverage(), 1500.0) == 0
                && sameSummary(edgeCaseSequential, edgeCaseParallel);
        System.out.println("Null employee/non-finite salaries skipped; null/blank departments included: "
                + edgeCaseSequential);
        System.out.println("Department-independent sequential/parallel validation: " + edgeCasesValid);
        if (!edgeCasesValid) {
            throw new IllegalStateException("Department-independent salary validation failed");
        }
        System.out.println("Null salary: not representable by Employee's primitive double field.");

        List<Employee> positiveOverflow = overflowEmployees(validDepartment, Double.MAX_VALUE);
        List<Employee> negativeOverflow = overflowEmployees(validDepartment, -Double.MAX_VALUE);
        verifyOverflowCase("Positive sum overflow", positiveOverflow,
                Double.POSITIVE_INFINITY, Double.MAX_VALUE);
        verifyOverflowCase("Negative sum overflow", negativeOverflow,
                Double.NEGATIVE_INFINITY, -Double.MAX_VALUE);
    }

    private static List<Employee> overflowEmployees(Department department, double salary) {
        List<Employee> employees = new ArrayList<Employee>();
        employees.add(new Employee(201, "OverflowOne", 30, "Other", department,
                salary, "Unknown", LocalDate.of(2020, 1, 1), true,
                Collections.<common.model.Project>emptyList()));
        employees.add(new Employee(202, "OverflowTwo", 30, "Other", department,
                salary, "Unknown", LocalDate.of(2020, 1, 1), true,
                Collections.<common.model.Project>emptyList()));
        return employees;
    }

    private static void verifyOverflowCase(String label, List<Employee> employees,
                                           double expectedSum, double expectedAverage) {
        EmployeeSalarySummary sequential = summarize(employees);
        EmployeeSalarySummary parallel = employees.parallelStream()
                .collect(salarySummaryCollector());
        boolean correct = sequential.getCount() == 2L
                && Double.compare(sequential.getSum(), expectedSum) == 0
                && Double.compare(sequential.getAverage(), expectedAverage) == 0
                && sameSummary(sequential, parallel);
        System.out.println(label + " sequential: " + sequential);
        System.out.println(label + " parallel:   " + parallel);
        System.out.println(label + " validation: " + correct);
        if (!correct) {
            throw new IllegalStateException(label + " validation failed");
        }
    }
}
