package java8.functionalinterface;

import common.data.EmployeeData;
import common.model.Employee;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/*
 * Problem: Filter employees with reusable and composable Predicate criteria.
 * Approach: Imperatively retain non-null elements accepted by the predicate.
 * Time: O(n) predicate checks; space: O(k) for k matches.
 */
public class P034_PredicateFilter {
    private P034_PredicateFilter() {
    }

    private static <T> List<T> filter(List<T> values, Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate, "predicate");
        List<T> result = new ArrayList<T>();
        if (values == null) {
            return result;
        }
        for (T value : values) {
            if (value != null && predicate.test(value)) {
                result.add(value);
            }
        }
        return result;
    }

    private static List<String> names(List<Employee> employees) {
        List<String> result = new ArrayList<String>();
        for (Employee employee : employees) {
            result.add(employee.getName());
        }
        return result;
    }

    public static void main(String[] args) {
        List<Employee> employees = EmployeeData.getEmployees();
        Predicate<Employee> ageAtLeast25 = employee -> employee.getAge() >= 25;
        Predicate<Employee> active = Employee::isActive;

        List<Employee> ageAndActive = filter(employees, ageAtLeast25.and(active));
        List<Employee> activeOrSenior = filter(employees,
                active.or(employee -> employee.getAge() >= 40));
        List<Employee> inactive = filter(employees, active.negate());

        if (!filter(null, ageAtLeast25).isEmpty()
                || !filter(Collections.<Employee>emptyList(), ageAtLeast25).isEmpty()) {
            throw new AssertionError("Null or empty input should produce no matches");
        }
        List<Employee> duplicates = new ArrayList<Employee>();
        duplicates.add(employees.get(0));
        duplicates.add(null);
        duplicates.add(employees.get(0));
        if (filter(duplicates, ageAtLeast25).size() != 2) {
            throw new AssertionError("Filtering must preserve duplicates and skip null elements");
        }

        System.out.println("Age >= 25 and active: " + names(ageAndActive));
        System.out.println("Active or age >= 40: " + names(activeOrSenior));
        System.out.println("Not active: " + names(inactive));
        System.out.println("Null/empty input, null elements, and duplicates passed");
    }
}
