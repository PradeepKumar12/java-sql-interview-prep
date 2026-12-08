package java8.usingstream.advanced;

import common.data.EmployeeData;
import common.model.Employee;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/*
 * Problem: Return every employee tied for the highest finite salary in each department.
 * Approach: Group valid employees, find each group's maximum salary, then retain all employees at that maximum.
 * Time: O(n log d + sum(k log k)) for n employees, d departments, and k employees per department.
 * Space: O(n) for grouped employees and the result.
 */
public final class P223_HighestPaidPerDepartmentUsingStream {
    private static final Comparator<Employee> EMPLOYEE_ORDER =
            Comparator.comparingInt(Employee::getId)
                    .thenComparing(Employee::getName,
                            Comparator.nullsLast(Comparator.<String>naturalOrder()));

    private P223_HighestPaidPerDepartmentUsingStream() {
    }

    public static Map<String, List<Employee>> highestPaidByDepartment(
            List<Employee> employees) {
        if (employees == null || employees.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, List<Employee>> grouped = employees.stream()
                .filter(employee -> employee != null)
                .filter(employee -> employee.getDepartment() != null)
                .filter(employee -> employee.getDepartment().getName() != null)
                .filter(employee -> !employee.getDepartment().getName().trim().isEmpty())
                .filter(employee -> Double.isFinite(employee.getSalary()))
                .collect(Collectors.groupingBy(
                        employee -> employee.getDepartment().getName().trim(),
                        TreeMap::new,
                        Collectors.toList()));

        Map<String, List<Employee>> result = grouped.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> highestPaidEmployees(entry.getValue()),
                        (first, ignored) -> first,
                        TreeMap::new));
        return Collections.unmodifiableMap(result);
    }

    private static List<Employee> highestPaidEmployees(List<Employee> employees) {
        double maximumSalary = employees.stream()
                .mapToDouble(employee -> normalizedSalary(employee.getSalary()))
                .max()
                .orElse(Double.NaN);

        return Collections.unmodifiableList(employees.stream()
                .filter(employee -> Double.compare(
                        normalizedSalary(employee.getSalary()), maximumSalary) == 0)
                .distinct()
                .sorted(EMPLOYEE_ORDER)
                .collect(Collectors.toList()));
    }

    private static double normalizedSalary(double salary) {
        return salary == 0.0 ? 0.0 : salary;
    }

    public static void main(String[] args) {
        System.out.println("Highest-paid employees by department: "
                + highestPaidByDepartment(EmployeeData.getEmployees()));
        System.out.println("Empty input: "
                + highestPaidByDepartment(Collections.<Employee>emptyList()));
        System.out.println("Null input: " + highestPaidByDepartment(null));
    }
}
