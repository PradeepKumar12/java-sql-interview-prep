package java8.usingstream.intermediate;

import common.data.EmployeeData;
import common.model.Employee;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/*
 * Problem: Map each valid project name to its distinct assigned employees.
 * Approach: Flatten employee project lists, group by trimmed project name, then de-duplicate and sort employees.
 * Time: O(a log q + sum(r log r)) for a assignments, q project keys, and r employees per project.
 * Space: O(a) for the grouped assignment data and result.
 */
public final class P125_EmployeeProjectsFlatMapUsingStream {
    private static final Comparator<Employee> EMPLOYEE_ORDER =
            Comparator.comparingInt(Employee::getId)
                    .thenComparing(Employee::getName,
                            Comparator.nullsLast(Comparator.<String>naturalOrder()));

    private P125_EmployeeProjectsFlatMapUsingStream() {
    }

    public static Map<String, List<Employee>> employeesByProject(List<Employee> employees) {
        if (employees == null || employees.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, List<Employee>> assignments = employees.stream()
                .filter(employee -> employee != null)
                .flatMap(employee -> employee.getProjects().stream()
                        .filter(project -> project != null)
                        .filter(project -> project.getName() != null)
                        .map(project -> project.getName().trim())
                        .filter(projectName -> !projectName.isEmpty())
                        .map(projectName -> new java.util.AbstractMap.SimpleEntry<String, Employee>(
                                projectName, employee)))
                .collect(Collectors.groupingBy(
                        Map.Entry::getKey,
                        TreeMap::new,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toList())));

        Map<String, List<Employee>> result = assignments.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> sortedUniqueEmployees(entry.getValue()),
                        (first, ignored) -> first,
                        TreeMap::new));
        return Collections.unmodifiableMap(result);
    }

    private static List<Employee> sortedUniqueEmployees(List<Employee> employees) {
        List<Employee> distinctEmployees = employees.stream()
                .distinct()
                .sorted(EMPLOYEE_ORDER)
                .collect(Collectors.toCollection(ArrayList::new));
        return Collections.unmodifiableList(distinctEmployees);
    }

    public static void main(String[] args) {
        System.out.println("Employees by project: "
                + employeesByProject(EmployeeData.getEmployees()));
        System.out.println("Empty input: "
                + employeesByProject(Collections.<Employee>emptyList()));
        System.out.println("Null input: " + employeesByProject(null));
    }
}
