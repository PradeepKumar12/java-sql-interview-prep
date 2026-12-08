package java8.usingstream.advanced;

import common.data.EmployeeData;
import common.model.Employee;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/*
 * Problem: Demonstrate deferred stream traversal and short-circuiting with employee data.
 * Approach: Trace sequential intermediate stages with counters, then trigger them with limit/collect
 *           and findFirst; null and empty sources produce empty results.
 * Time: O(k) for limit(k); findFirst is O(n) worst case.
 * Space: O(k) for the limited result; O(1) additional space for findFirst.
 */
public final class P225_LazyEvaluationUsingStream {
    private P225_LazyEvaluationUsingStream() {
    }

    private static List<String> firstThreeNames(List<Employee> employees) {
        if (employees == null || employees.isEmpty()) {
            return Collections.emptyList();
        }

        return employees.stream()
                .filter(employee -> employee != null)
                .map(Employee::getName)
                .filter(P225_LazyEvaluationUsingStream::hasText)
                .limit(3)
                .collect(Collectors.toList());
    }

    private static Optional<String> firstNameStartingWith(
            List<Employee> employees, final String prefix) {
        if (employees == null || employees.isEmpty() || !hasText(prefix)) {
            return Optional.empty();
        }

        return employees.stream()
                .filter(employee -> employee != null)
                .map(Employee::getName)
                .filter(P225_LazyEvaluationUsingStream::hasText)
                .filter(name -> name.startsWith(prefix))
                .findFirst();
    }

    private static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private static Stream<Employee> tracedEmployeeStream(
            List<Employee> employees, final AtomicInteger visitedCount,
            final AtomicInteger mappedCount) {
        return employees.stream()
                .peek(employee -> {
                    visitedCount.incrementAndGet();
                    System.out.println("  source: " + employee);
                })
                .filter(employee -> employee != null)
                .map(employee -> {
                    mappedCount.incrementAndGet();
                    System.out.println("  map name: " + employee.getName());
                    return employee;
                });
    }

    public static void main(String[] args) {
        List<Employee> employees = new ArrayList<Employee>(EmployeeData.getEmployees());
        employees.add(2, null); // The pipeline ignores null records without disrupting its trace.

        AtomicInteger visited = new AtomicInteger();
        AtomicInteger mapped = new AtomicInteger();
        Stream<Employee> limitedPipeline = tracedEmployeeStream(employees, visited, mapped)
                .filter(employee -> employee.getName() != null)
                .limit(3);

        System.out.println("Before terminal operation: visited=" + visited.get()
                + ", mapped=" + mapped.get());
        List<String> firstThree = limitedPipeline
                .map(Employee::getName)
                .collect(Collectors.toList());
        System.out.println("After limit(3) terminal operation: visited=" + visited.get()
                + ", mapped=" + mapped.get());
        System.out.println("First three employee names: " + firstThree);

        AtomicInteger candidates = new AtomicInteger();
        Optional<String> firstMatch = employees.stream()
                .filter(employee -> employee != null)
                .map(Employee::getName)
                .filter(P225_LazyEvaluationUsingStream::hasText)
                .peek(name -> {
                    candidates.incrementAndGet();
                    System.out.println("  findFirst candidate: " + name);
                })
                .filter(name -> name.startsWith("M"))
                .findFirst();
        System.out.println("First name starting with M: " + firstMatch
                + " (candidates checked=" + candidates.get() + ')');

        System.out.println("Empty source result: "
                + firstThreeNames(Collections.<Employee>emptyList()));
        System.out.println("Null source result: " + firstThreeNames(null));
        System.out.println("No matching name: "
                + firstNameStartingWith(employees, "NotPresent"));
        System.out.println("Null source match: " + firstNameStartingWith(null, "A"));
    }
}
