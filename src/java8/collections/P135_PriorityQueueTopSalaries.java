package java8.collections;

import common.data.EmployeeData;
import common.model.Employee;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.PriorityQueue;

/*
 * Problem: Return the top k employees by salary, preserving tied salary values.
 * Approach: Keep the best k in a min-heap; ties prefer lower IDs, then input order.
 * Time: O(n log k), including sorting the retained results. Space: O(k).
 */
public final class P135_PriorityQueueTopSalaries {
    private P135_PriorityQueueTopSalaries() {
    }

    public static List<Employee> topSalaries(List<Employee> employees, int k) {
        if (employees == null || employees.isEmpty() || k <= 0) {
            return Collections.emptyList();
        }

        PriorityQueue<RankedEmployee> heap =
                new PriorityQueue<RankedEmployee>(Math.min(k, employees.size()), WORST_FIRST);
        for (int index = 0; index < employees.size(); index++) {
            Employee employee = employees.get(index);
            if (employee == null) {
                continue;
            }

            RankedEmployee candidate = new RankedEmployee(employee, index);
            if (heap.size() < k) {
                heap.offer(candidate);
            } else if (WORST_FIRST.compare(candidate, heap.peek()) > 0) {
                heap.poll();
                heap.offer(candidate);
            }
        }

        List<RankedEmployee> rankedResults = new ArrayList<RankedEmployee>(heap);
        Collections.sort(rankedResults, BEST_FIRST);
        List<Employee> result = new ArrayList<Employee>(rankedResults.size());
        for (RankedEmployee rankedEmployee : rankedResults) {
            result.add(rankedEmployee.employee);
        }
        return Collections.unmodifiableList(result);
    }

    private static final Comparator<RankedEmployee> WORST_FIRST =
            new Comparator<RankedEmployee>() {
                @Override
                public int compare(RankedEmployee first, RankedEmployee second) {
                    int salaryComparison = Double.compare(
                            first.employee.getSalary(), second.employee.getSalary());
                    if (salaryComparison != 0) {
                        return salaryComparison;
                    }
                    int idComparison = Integer.compare(second.employee.getId(), first.employee.getId());
                    if (idComparison != 0) {
                        return idComparison;
                    }
                    int nameComparison = compareNames(
                            second.employee.getName(), first.employee.getName());
                    if (nameComparison != 0) {
                        return nameComparison;
                    }
                    return Integer.compare(second.inputIndex, first.inputIndex);
                }
            };

    private static final Comparator<RankedEmployee> BEST_FIRST =
            new Comparator<RankedEmployee>() {
                @Override
                public int compare(RankedEmployee first, RankedEmployee second) {
                    int salaryComparison = Double.compare(
                            second.employee.getSalary(), first.employee.getSalary());
                    if (salaryComparison != 0) {
                        return salaryComparison;
                    }
                    int idComparison = Integer.compare(
                            first.employee.getId(), second.employee.getId());
                    if (idComparison != 0) {
                        return idComparison;
                    }
                    int nameComparison = compareNames(
                            first.employee.getName(), second.employee.getName());
                    if (nameComparison != 0) {
                        return nameComparison;
                    }
                    return Integer.compare(first.inputIndex, second.inputIndex);
                }
            };

    private static int compareNames(String first, String second) {
        if (first == null) {
            return second == null ? 0 : -1;
        }
        return second == null ? 1 : first.compareTo(second);
    }

    public static void main(String[] args) {
        List<Employee> topFive = topSalaries(EmployeeData.getEmployees(), 5);
        List<String> display = new ArrayList<String>();
        for (Employee employee : topFive) {
            display.add(employee.getName() + " ($"
                    + String.format(Locale.ROOT, "%.0f", employee.getSalary()) + ")");
        }

        System.out.println("Top 5 employees (salary descending; ties by ID): " + display);
        System.out.println("Heap head policy: worst retained salary; ties prefer highest ID");
        System.out.println("Returned results are sorted explicitly, not by heap iteration order");
        System.out.println("Null input result count: " + topSalaries(null, 3).size());
        System.out.println("Non-positive k result count: "
                + topSalaries(EmployeeData.getEmployees(), 0).size());
    }

    private static final class RankedEmployee {
        private final Employee employee;
        private final int inputIndex;

        private RankedEmployee(Employee employee, int inputIndex) {
            this.employee = employee;
            this.inputIndex = inputIndex;
        }
    }
}
