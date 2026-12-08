package java8.usingstream.intermediate;

import common.data.EmployeeData;
import common.model.Employee;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/*
 * Problem: Return all employees in the top three distinct valid salary ranks.
 * Approach: Select the three highest distinct salaries, then filter and deterministically sort their employees.
 * Time: O(n log n) for sorting salaries and matching employees.
 * Space: O(n) for the ranked salary list and returned employees.
 */
public final class P126_TopThreeEarnersUsingStream {
    private static final Comparator<Employee> EMPLOYEE_ORDER =
            Comparator.comparingDouble(
                            (Employee employee) -> normalizedSalary(employee.getSalary()))
                    .reversed()
                    .thenComparingInt(Employee::getId)
                    .thenComparing(Employee::getName,
                            Comparator.nullsLast(Comparator.<String>naturalOrder()));

    private P126_TopThreeEarnersUsingStream() {
    }

    public static List<Employee> topThreeSalaryRanks(List<Employee> employees) {
        if (employees == null || employees.isEmpty()) {
            return Collections.emptyList();
        }

        List<Double> topSalaries = employees.stream()
                .filter(employee -> employee != null)
                .filter(employee -> Double.isFinite(employee.getSalary()))
                .map(employee -> normalizedSalary(employee.getSalary()))
                .distinct()
                .sorted(Comparator.reverseOrder())
                .limit(3)
                .collect(Collectors.toList());

        if (topSalaries.size() < 3) {
            return Collections.emptyList();
        }

        return Collections.unmodifiableList(employees.stream()
                .filter(employee -> employee != null)
                .filter(employee -> Double.isFinite(employee.getSalary()))
                .filter(employee -> topSalaries.contains(normalizedSalary(employee.getSalary())))
                .distinct()
                .sorted(EMPLOYEE_ORDER)
                .collect(Collectors.toList()));
    }

    private static double normalizedSalary(double salary) {
        return salary == 0.0 ? 0.0 : salary;
    }

    public static void main(String[] args) {
        System.out.println("Top three distinct salary ranks: "
                + topThreeSalaryRanks(EmployeeData.getEmployees()));
        System.out.println("Empty input: "
                + topThreeSalaryRanks(Collections.<Employee>emptyList()));
        System.out.println("Null input: " + topThreeSalaryRanks(null));
    }
}
