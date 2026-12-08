package java8.optional;

import common.data.EmployeeData;
import common.model.Employee;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/*
 * Problem: Find an employee by ID or name and represent absence with Optional.
 * Approach: Search in input order, skip null records, and return the first match.
 * Time: O(n) per lookup; space: O(1) auxiliary.
 */
public class P040_FindEmployee {
    private P040_FindEmployee() {
    }

    private static Optional<Employee> findById(List<Employee> employees, Integer id) {
        if (employees == null || id == null) {
            return Optional.empty();
        }
        for (Employee employee : employees) {
            if (employee != null && employee.getId() == id.intValue()) {
                return Optional.of(employee);
            }
        }
        return Optional.empty();
    }

    private static Optional<Employee> findByName(List<Employee> employees, String name) {
        if (employees == null || name == null) {
            return Optional.empty();
        }
        for (Employee employee : employees) {
            if (employee != null && name.equals(employee.getName())) {
                return Optional.of(employee);
            }
        }
        return Optional.empty();
    }

    private static Employee defaultEmployee(List<Employee> employees) {
        if (employees != null) {
            for (Employee employee : employees) {
                if (employee != null) {
                    return employee;
                }
            }
        }
        return new Employee(-1, "Unknown", 0, null, null, 0.0, null,
                null, false, Collections.<common.model.Project>emptyList());
    }

    public static void main(String[] args) {
        List<Employee> employees = EmployeeData.getEmployees();
        Optional<Employee> foundById = findById(employees, 1);
        Optional<Employee> missingById = findById(employees, 999);
        Optional<Employee> foundByName = findByName(employees, "Kabir");
        List<Employee> edgeCaseEmployees = new ArrayList<Employee>();
        edgeCaseEmployees.add(null);
        edgeCaseEmployees.add(new Employee(20, null, 0, null, null, 0.0, null,
                null, false, Collections.<common.model.Project>emptyList()));

        Employee eagerDefault = foundById.orElse(defaultEmployee(employees));
        Employee lazyDefaultForMatch = foundById.orElseGet(
                () -> defaultEmployee(employees));
        Employee lazyDefaultForMissing = missingById.orElseGet(
                () -> defaultEmployee(employees));

        if (findById(null, 1).isPresent()
                || findById(employees, null).isPresent()
                || findById(null, null).isPresent()
                || findById(Collections.<Employee>emptyList(), 1).isPresent()
                || findById(employees, 999).isPresent()
                || findByName(employees, null).isPresent()
                || findByName(null, "Aarav").isPresent()
                || findByName(Collections.<Employee>emptyList(), "Aarav").isPresent()
                || findByName(edgeCaseEmployees, "Aarav").isPresent()
                || findByName(employees, "Kabir").map(Employee::getId).orElse(-1) != 3) {
            throw new AssertionError("Optional lookup edge case failed");
        }
        if (!"Unknown".equals(defaultEmployee(Collections.<Employee>emptyList()).getName())) {
            throw new AssertionError("Empty input should use the safe fallback employee");
        }

        System.out.println("Lookup ID 1: " + foundById);
        System.out.println("Lookup ID 999: " + missingById);
        System.out.println("First name match for Kabir: " + foundByName);
        System.out.println("orElse default: " + eagerDefault);
        System.out.println("orElseGet default for match: " + lazyDefaultForMatch);
        System.out.println("orElseGet default for missing ID: " + lazyDefaultForMissing);
        System.out.println("Null inputs and first-match duplicate policy passed");
    }
}
