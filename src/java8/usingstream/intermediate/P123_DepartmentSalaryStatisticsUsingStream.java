package java8.usingstream.intermediate;

import common.data.EmployeeData;
import common.model.Employee;

import java.util.ArrayList;
import java.util.Collections;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/*
 * Problem: Produce finite salary summary statistics for every department.
 * Approach: Filter invalid records and salaries, then summarize grouped department salaries.
 * Time: O(n) average time to group and reduce.
 * Space: O(d) for department result maps and statistics.
 */
public final class P123_DepartmentSalaryStatisticsUsingStream {
    private P123_DepartmentSalaryStatisticsUsingStream() {
    }

    public static Map<String, DoubleSummaryStatistics> salaryStatisticsByDepartment(
            List<Employee> employees) {
        if (employees == null || employees.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, DoubleSummaryStatistics> statistics =
                employees.stream()
                        .filter(employee -> employee != null)
                        .filter(employee -> employee.getDepartment() != null)
                        .filter(employee -> employee.getDepartment().getName() != null)
                        .filter(employee -> !employee.getDepartment().getName().trim().isEmpty())
                        .filter(employee -> Double.isFinite(employee.getSalary()))
                        .collect(Collectors.groupingBy(
                                employee -> employee.getDepartment().getName().trim(),
                                () -> new TreeMap<String, DoubleSummaryStatistics>(),
                                Collectors.summarizingDouble(Employee::getSalary)));
        return Collections.unmodifiableMap(statistics);
    }

    private static void printStatistics(Map<String, DoubleSummaryStatistics> statistics) {
        for (Map.Entry<String, DoubleSummaryStatistics> entry : statistics.entrySet()) {
            DoubleSummaryStatistics value = entry.getValue();
            System.out.printf("%s={count=%d, sum=%.1f, min=%.1f, avg=%.1f, max=%.1f}%n",
                    entry.getKey(), value.getCount(), value.getSum(),
                    value.getMin(), value.getAverage(), value.getMax());
        }
    }

    public static void main(String[] args) {
        Map<String, DoubleSummaryStatistics> shared =
                salaryStatisticsByDepartment(EmployeeData.getEmployees());
        System.out.println("Shared data statistics:");
        printStatistics(shared);
        System.out.println("Empty input: "
                + salaryStatisticsByDepartment(Collections.<Employee>emptyList()));
        System.out.println("Null input: " + salaryStatisticsByDepartment(null));

        List<Employee> edgeInput = new ArrayList<Employee>();
        edgeInput.add(EmployeeData.getEmployees().get(0));
        edgeInput.add(EmployeeData.getEmployees().get(2));
        edgeInput.add(null);
        edgeInput.add(EmployeeData.getEmployees().get(9));
        System.out.println("Null/tie edge:");
        printStatistics(salaryStatisticsByDepartment(edgeInput));
    }
}
