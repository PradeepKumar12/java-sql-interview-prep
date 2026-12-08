package java8.usingstream.basic;

import common.data.EmployeeData;
import common.model.Employee;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/*
 * Problem: Group employee names by department name using streams.
 * Approach: Filter incomplete records and group into an encounter-order LinkedHashMap.
 * Time: O(n) expected using hash-based grouping.
 * Space: O(n).
 */
public class P023_GroupEmployeesByDepartmentUsingStream {
    public static Map<String, List<String>> groupEmployeeNamesByDepartment(List<Employee> employees) {
        if (employees == null) {
            return Collections.emptyMap();
        }

        Map<String, List<String>> grouped = employees.stream()
                .filter(employee -> employee != null)
                .filter(employee -> employee.getDepartment() != null)
                .filter(employee -> employee.getDepartment().getName() != null)
                .filter(employee -> employee.getName() != null)
                .collect(Collectors.groupingBy(
                        employee -> employee.getDepartment().getName(),
                        LinkedHashMap<String, List<String>>::new,
                        Collectors.mapping(Employee::getName, Collectors.toList())));

        // Wrap each collected list in place; copying or sorting would add work beyond the single pass.
        for (Map.Entry<String, List<String>> entry : grouped.entrySet()) {
            entry.setValue(Collections.unmodifiableList(entry.getValue()));
        }
        return Collections.unmodifiableMap(grouped);
    }

    public static void main(String[] args) {
        Map<String, List<String>> result =
                groupEmployeeNamesByDepartment(EmployeeData.getEmployees());

        if (!new ArrayList<String>(result.keySet())
                .equals(Arrays.asList("Engineering", "Sales", "HR"))) {
            throw new AssertionError("Department encounter order was not preserved");
        }
        if (!result.get("Engineering")
                .equals(Arrays.asList("Aarav", "Diya", "Kabir", "Vikram", "Isha"))) {
            throw new AssertionError("Employee encounter order was not preserved");
        }
        if (!result.get("Sales").equals(Arrays.asList("Meera", "Rohan", "Sana", "Kabir"))
                || !result.get("HR").equals(Arrays.asList("Anil", "Priya", "Neha"))) {
            throw new AssertionError("Department grouping failed");
        }

        List<Employee> duplicateInput = new ArrayList<Employee>(EmployeeData.getEmployees());
        duplicateInput.add(duplicateInput.get(0));
        List<String> engineeringNames =
                groupEmployeeNamesByDepartment(duplicateInput).get("Engineering");
        if (!engineeringNames.equals(Arrays.asList("Aarav", "Diya", "Kabir", "Vikram", "Isha", "Aarav"))) {
            throw new AssertionError("Duplicate employee names or encounter order were not preserved");
        }
        if (!groupEmployeeNamesByDepartment(null).isEmpty()
                || !groupEmployeeNamesByDepartment(Collections.<Employee>emptyList()).isEmpty()) {
            throw new AssertionError("Empty-input grouping failed");
        }

        System.out.println("Employee names grouped by department:");
        for (Map.Entry<String, List<String>> entry : result.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
        }
        System.out.println("Encounter order, duplicates, null, and empty edge cases passed");
    }
}
