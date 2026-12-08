package java8.usingstream.intermediate;

import common.data.EmployeeData;
import common.model.Employee;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/*
 * Problem: Find the second-highest distinct valid salary in each department.
 * Approach: Normalize input, group distinct finite salaries, and retain the two greatest values per department.
 * Time: O(n + d log d) for the bounded sorting approach, worst bounded by salaries per department.
 * Space: O(n) for grouped data and O(d) for eligible results.
 */
public final class P122_SecondHighestSalaryByDepartmentUsingStream {
    private P122_SecondHighestSalaryByDepartmentUsingStream() {
    }

    public static Map<String, Double> findSecondHighestByDepartment(List<Employee> employees) {
        if (employees == null || employees.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, List<Double>> salariesByDepartment = employees.stream()
                .filter(employee -> employee != null)
                .filter(employee -> employee.getDepartment() != null)
                .filter(employee -> employee.getDepartment().getName() != null)
                .filter(employee -> !employee.getDepartment().getName().trim().isEmpty())
                .filter(employee -> Double.isFinite(employee.getSalary()))
                .collect(Collectors.groupingBy(
                        employee -> employee.getDepartment().getName().trim(),
                        LinkedHashMap<String, List<Double>>::new,
                        Collectors.mapping(Employee::getSalary, Collectors.toList())));

        Map<String, Double> result = new LinkedHashMap<String, Double>();
        List<String> departmentNames = new ArrayList<String>(salariesByDepartment.keySet());
        Collections.sort(departmentNames);
        for (String departmentName : departmentNames) {
            List<Double> distinctSalaries = salariesByDepartment.get(departmentName).stream()
                    .distinct()
                    .sorted(Collections.reverseOrder())
                    .collect(Collectors.toList());
            if (distinctSalaries.size() >= 2) {
                result.put(departmentName, distinctSalaries.get(1));
            }
        }
        return Collections.unmodifiableMap(result);
    }

    public static void main(String[] args) {
        Map<String, Double> shared = findSecondHighestByDepartment(EmployeeData.getEmployees());
        System.out.println("Shared data second-highest: " + shared);
        System.out.println("Empty input: " + findSecondHighestByDepartment(
                Collections.<Employee>emptyList()));
        System.out.println("Null input: " + findSecondHighestByDepartment(null));

        List<Employee> onlyTies = new ArrayList<Employee>();
        onlyTies.add(EmployeeData.getEmployees().get(0));
        onlyTies.add(EmployeeData.getEmployees().get(2));
        onlyTies.add(EmployeeData.getEmployees().get(11));
        onlyTies.add(null);
        System.out.println("Duplicate/tie edge: "
                + findSecondHighestByDepartment(onlyTies));
    }
}
