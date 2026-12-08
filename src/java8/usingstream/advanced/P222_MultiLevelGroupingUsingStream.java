package java8.usingstream.advanced;

import common.data.EmployeeData;
import common.model.Employee;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/*
 * Problem: Group valid employee names by department and then by gender.
 * Approach: Filter invalid grouping fields and use nested groupingBy with sorted, case-sensitive keys.
 * Time: O(n log d + n log g) where d and g are department and gender key counts.
 * Space: O(n) for names in the nested result.
 */
public final class P222_MultiLevelGroupingUsingStream {
    private P222_MultiLevelGroupingUsingStream() {
    }

    public static Map<String, Map<String, List<String>>> groupByDepartmentAndGender(
            List<Employee> employees) {
        if (employees == null || employees.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, Map<String, List<String>>> grouped = employees.stream()
                .filter(employee -> employee != null)
                .filter(employee -> employee.getDepartment() != null)
                .filter(employee -> hasText(employee.getDepartment().getName()))
                .filter(employee -> hasText(employee.getGender()))
                .filter(employee -> hasText(employee.getName()))
                .collect(Collectors.groupingBy(
                        employee -> employee.getDepartment().getName().trim(),
                        TreeMap::new,
                        Collectors.groupingBy(
                                employee -> employee.getGender().trim(),
                                TreeMap::new,
                                Collectors.mapping(
                                        Employee::getName,
                                        Collectors.collectingAndThen(
                                                Collectors.toList(),
                                                names -> Collections.unmodifiableList(names))))));

        Map<String, Map<String, List<String>>> immutableGroups = grouped.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> Collections.unmodifiableMap(entry.getValue()),
                        (first, ignored) -> first,
                        TreeMap::new));
        return Collections.unmodifiableMap(immutableGroups);
    }

    private static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static void main(String[] args) {
        System.out.println("Employees by department and gender: "
                + groupByDepartmentAndGender(EmployeeData.getEmployees()));
        System.out.println("Empty input: "
                + groupByDepartmentAndGender(Collections.<Employee>emptyList()));
        System.out.println("Null input: " + groupByDepartmentAndGender(null));
    }
}
