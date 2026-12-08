package java8.collectors;

import common.data.EmployeeData;
import common.model.Employee;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/*
 * Problem: Group employee names by department using a downstream collector.
 * Approach: Filter invalid records, then group names with mapping and groupingBy.
 * Time: O(n log d) with sorted department keys; O(n) expected with a hash map.
 * Space: O(n) for grouped names and the department map.
 */
public class P127_GroupingByDepartment {
    private P127_GroupingByDepartment() {
    }

    private static Map<String, List<String>> groupNamesByDepartment(
            List<Employee> employees) {
        if (employees == null || employees.isEmpty()) {
            return Collections.emptyMap();
        }

        List<Employee> eligibleEmployees = new ArrayList<Employee>();
        for (Employee employee : employees) {
            if (employee != null
                    && employee.getDepartment() != null
                    && employee.getDepartment().getName() != null
                    && employee.getName() != null) {
                eligibleEmployees.add(employee);
            }
        }

        return eligibleEmployees.stream().collect(Collectors.groupingBy(
                employee -> employee.getDepartment().getName(),
                TreeMap::new,
                Collectors.mapping(Employee::getName, Collectors.toList())));
    }

    public static void main(String[] args) {
        Map<String, List<String>> grouped =
                groupNamesByDepartment(EmployeeData.getEmployees());

        if (!groupNamesByDepartment(null).isEmpty()
                || !groupNamesByDepartment(Collections.<Employee>emptyList()).isEmpty()
                || grouped.get("Engineering") == null
                || grouped.get("Engineering").size() != 5
                || grouped.get("Sales") == null
                || grouped.get("Sales").size() != 4) {
            throw new AssertionError("Department grouping edge case failed");
        }

        System.out.println("Employee names by department: " + grouped);
        System.out.println("Missing department/name policy: skip invalid employee records");
    }
}
