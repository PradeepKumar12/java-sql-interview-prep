package java8.collectors;

import common.data.EmployeeData;
import common.model.Employee;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/*
 * Problem: Resolve duplicate employee-name keys while collecting a map.
 * Approach: Sum salaries for duplicate names; use a sorted map for stable output.
 * Time: O(n log k) with sorted keys; O(n) expected with a hash map.
 * Space: O(k) for k distinct employee names.
 */
public class P129_ToMapWithMerge {
    private P129_ToMapWithMerge() {
    }

    private static Map<String, Double> salaryTotalByName(List<Employee> employees) {
        if (employees == null || employees.isEmpty()) {
            return Collections.emptyMap();
        }
        return employees.stream()
                .filter(employee -> employee != null && employee.getName() != null)
                .collect(Collectors.toMap(
                        Employee::getName,
                        Employee::getSalary,
                        Double::sum,
                        TreeMap::new));
    }

    private static boolean twoArgumentToMapRejectsDuplicateName(
            List<Employee> employees) {
        if (employees == null) {
            return false;
        }
        try {
            employees.stream()
                    .filter(employee -> employee != null && employee.getName() != null)
                    .collect(Collectors.toMap(Employee::getName, Employee::getSalary));
            return false;
        } catch (IllegalStateException duplicateKey) {
            return true;
        }
    }

    public static void main(String[] args) {
        List<Employee> employees = EmployeeData.getEmployees();
        Map<String, Double> totals = salaryTotalByName(employees);
        Double kabirTotal = totals.get("Kabir");

        if (kabirTotal == null
                || Math.abs(kabirTotal.doubleValue() - 150000.0) > 0.000001
                || !twoArgumentToMapRejectsDuplicateName(employees)
                || !salaryTotalByName(null).isEmpty()
                || !salaryTotalByName(Collections.<Employee>emptyList()).isEmpty()) {
            throw new AssertionError("toMap duplicate merge edge case failed");
        }

        System.out.println("Total salary by employee name (duplicate names summed): "
                + totals);
        System.out.println("Two-argument toMap rejects duplicate names: "
                + twoArgumentToMapRejectsDuplicateName(employees));
        System.out.println("Null and empty inputs produce an empty map: "
                + salaryTotalByName(null).isEmpty());
    }
}
