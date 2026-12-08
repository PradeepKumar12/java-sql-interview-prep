package java8.optional;

import common.data.EmployeeData;
import common.model.Department;
import common.model.Employee;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/*
 * Problem: Demonstrate Optional.map and Optional.flatMap with an employee lookup.
 * Approach: Map an employee to an Optional department name, then flatten that result.
 * Time: O(n) for lookup; O(1) per Optional transformation.
 * Space: O(1) auxiliary, excluding the employee data.
 */
public class P041_MapAndFlatMap {
    private P041_MapAndFlatMap() {
    }

    private static Optional<Employee> findById(List<Employee> employees, int id) {
        if (employees == null) {
            return Optional.empty();
        }
        for (Employee employee : employees) {
            if (employee != null && employee.getId() == id) {
                return Optional.of(employee);
            }
        }
        return Optional.empty();
    }

    private static Optional<String> departmentName(Employee employee) {
        if (employee == null) {
            return Optional.empty();
        }
        Department department = employee.getDepartment();
        return department == null
                ? Optional.<String>empty()
                : Optional.ofNullable(department.getName());
    }

    public static void main(String[] args) {
        List<Employee> employees = EmployeeData.getEmployees();
        Optional<Employee> found = findById(employees, 1);
        Optional<Employee> missing = findById(employees, -1);

        Optional<String> mappedName = found.map(Employee::getName)
                .map(name -> name.toUpperCase(Locale.ROOT));
        Optional<Optional<String>> nestedDepartmentName = found.map(
                P041_MapAndFlatMap::departmentName);
        Optional<String> flattenedDepartmentName = found.flatMap(
                P041_MapAndFlatMap::departmentName);
        Optional<String> missingDepartmentName = missing.flatMap(
                P041_MapAndFlatMap::departmentName);
        Optional<String> nullMappedResult = found.map(employee -> (String) null);

        if (!"AARAV".equals(mappedName.orElse(null))
                || !nestedDepartmentName.isPresent()
                || !nestedDepartmentName.orElse(Optional.<String>empty()).isPresent()
                || !"Engineering".equals(flattenedDepartmentName.orElse(null))
                || missingDepartmentName.isPresent()
                || nullMappedResult.isPresent()
                || findById(null, 1).isPresent()
                || findById(employees, 999).isPresent()) {
            throw new AssertionError("Optional map/flatMap edge case failed");
        }

        System.out.println("map to uppercase name: " + mappedName);
        System.out.println("map to nested Optional: " + nestedDepartmentName);
        System.out.println("flatMap department name: " + flattenedDepartmentName);
        System.out.println("flatMap for missing employee: " + missingDepartmentName);
        System.out.println("map of null result: " + nullMappedResult);
    }
}
