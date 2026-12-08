package java8.lambda;

import common.data.EmployeeData;
import common.model.Employee;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/*
 * Problem: Sort employees by name and then by salary with Comparator.
 * Approach: Sort defensive list copies; skip null records and put null names last.
 * Time: O(n log n); space: O(n) for the copied lists.
 */
public class P031_SortEmployeesWithComparator {
    private static final Comparator<Employee> BY_NAME =
            Comparator.comparing((Employee employee) -> employee.getName(),
                    Comparator.nullsLast(String::compareTo));

    private static final Comparator<Employee> BY_NAME_THEN_SALARY =
            BY_NAME.thenComparingDouble(Employee::getSalary);

    private P031_SortEmployeesWithComparator() {
    }

    private static List<Employee> sortedCopy(List<Employee> employees,
                                              Comparator<Employee> comparator) {
        List<Employee> result = new ArrayList<Employee>();
        if (employees != null) {
            for (Employee employee : employees) {
                if (employee != null) {
                    result.add(employee);
                }
            }
        }
        result.sort(comparator);
        return result;
    }

    private static String describe(List<Employee> employees) {
        List<String> descriptions = new ArrayList<String>();
        for (Employee employee : employees) {
            descriptions.add(employee.getName() + "/" + (long) employee.getSalary());
        }
        return descriptions.toString();
    }

    private static boolean containsSameObject(List<Employee> employees, Employee target) {
        for (Employee employee : employees) {
            if (employee == target) {
                return true;
            }
        }
        return false;
    }

    public static void main(String[] args) {
        List<Employee> original = EmployeeData.getEmployees();
        Employee kabir = original.get(2);
        Employee lowerPaidKabir = new Employee(13, kabir.getName(), kabir.getAge(),
                kabir.getGender(), kabir.getDepartment(), 50000.0, kabir.getCity(),
                kabir.getJoiningDate(), kabir.isActive(), kabir.getProjects());
        List<Employee> comparisonInput = new ArrayList<Employee>(original);
        comparisonInput.add(lowerPaidKabir);

        List<Employee> byName = sortedCopy(comparisonInput, BY_NAME);
        List<Employee> byNameAndSalary = sortedCopy(comparisonInput, BY_NAME_THEN_SALARY);
        for (Employee employee : original) {
            if (!containsSameObject(byName, employee)
                    || !containsSameObject(byNameAndSalary, employee)) {
                throw new AssertionError("Sorting must retain the original employee objects");
            }
        }
        if (!original.get(0).getName().equals("Aarav")) {
            throw new AssertionError("The source list was modified");
        }

        List<Employee> withNullRecord = new ArrayList<Employee>(comparisonInput);
        withNullRecord.add(null);
        if (sortedCopy(null, BY_NAME).size() != 0
                || !sortedCopy(Collections.<Employee>emptyList(), BY_NAME).isEmpty()
                || sortedCopy(withNullRecord, BY_NAME).size() != comparisonInput.size()) {
            throw new AssertionError("Null or empty list policy failed");
        }

        System.out.println("Sorted by name: " + describe(byName));
        System.out.println("Sorted by name then salary: " + describe(byNameAndSalary));
        System.out.println("Null list, empty list, duplicate names, and source preservation passed");
    }
}
