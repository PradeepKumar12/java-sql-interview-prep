package java8.usingstream.advanced;

import common.data.EmployeeData;
import common.model.Employee;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/*
 * Problem: Find the Nth-highest distinct finite employee salary for a 1-based N.
 * Approach: Validate N, discard invalid records, normalize zero, then distinct-sort and select with skip/findFirst.
 * Time: O(n log n) for n valid employees.
 * Space: O(n) for distinct salary values collected by the stream.
 */
public final class P221_NthHighestSalaryUsingStream {
    private P221_NthHighestSalaryUsingStream() {
    }

    public static Optional<Double> nthHighestSalary(List<Employee> employees, int n) {
        if (employees == null || employees.isEmpty() || n <= 0) {
            return Optional.empty();
        }

        List<Double> distinctSalaries = employees.stream()
                .filter(employee -> employee != null)
                .filter(employee -> Double.isFinite(employee.getSalary()))
                .map(employee -> normalizedSalary(employee.getSalary()))
                .distinct()
                .sorted(Comparator.reverseOrder())
                .collect(Collectors.toList());

        return distinctSalaries.stream()
                .skip(n - 1L)
                .findFirst();
    }

    private static double normalizedSalary(double salary) {
        return salary == 0.0 ? 0.0 : salary;
    }

    public static void main(String[] args) {
        List<Employee> employees = EmployeeData.getEmployees();
        System.out.println("N=2 salary: " + nthHighestSalary(employees, 2));
        System.out.println("N=1 salary: " + nthHighestSalary(employees, 1));
        System.out.println("N=0 salary: " + nthHighestSalary(employees, 0));
        System.out.println("N beyond distinct ranks: "
                + nthHighestSalary(employees, employees.size() + 1));
        System.out.println("Null input: " + nthHighestSalary(null, 1));
        System.out.println("Empty input: "
                + nthHighestSalary(Collections.<Employee>emptyList(), 1));
    }
}
