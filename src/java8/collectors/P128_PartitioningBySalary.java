package java8.collectors;

import common.data.EmployeeData;
import common.model.Employee;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/*
 * Problem: Partition employee salaries at an inclusive minimum-salary threshold.
 * Approach: Filter null records and use partitioningBy with a downstream mapping.
 * Time: O(n); space: O(n) for the partitioned salary lists.
 */
public class P128_PartitioningBySalary {
    private static final double MINIMUM_SALARY = 65000.0;

    private P128_PartitioningBySalary() {
    }

    private static Map<Boolean, List<Double>> partitionSalaries(
            List<Employee> employees, double threshold) {
        if (Double.isNaN(threshold) || Double.isInfinite(threshold)) {
            throw new IllegalArgumentException("Threshold must be finite");
        }

        List<Employee> nonNullEmployees = new ArrayList<Employee>();
        if (employees != null) {
            for (Employee employee : employees) {
                if (employee != null) {
                    nonNullEmployees.add(employee);
                }
            }
        }

        return nonNullEmployees.stream().collect(Collectors.partitioningBy(
                employee -> employee.getSalary() >= threshold,
                Collectors.mapping(Employee::getSalary, Collectors.toList())));
    }

    public static void main(String[] args) {
        Map<Boolean, List<Double>> partitions =
                partitionSalaries(EmployeeData.getEmployees(), MINIMUM_SALARY);
        Map<Boolean, List<Double>> emptyPartitions =
                partitionSalaries(Collections.<Employee>emptyList(), MINIMUM_SALARY);

        if (!partitions.containsKey(Boolean.TRUE)
                || !partitions.containsKey(Boolean.FALSE)
                || !partitions.get(Boolean.TRUE).contains(MINIMUM_SALARY)
                || !emptyPartitions.get(Boolean.TRUE).isEmpty()
                || !emptyPartitions.get(Boolean.FALSE).isEmpty()
                || !partitionSalaries(null, MINIMUM_SALARY).get(Boolean.TRUE).isEmpty()) {
            throw new AssertionError("Salary partitioning edge case failed");
        }

        System.out.println("Salary threshold (inclusive): " + MINIMUM_SALARY);
        System.out.println("At or above threshold: " + partitions.get(Boolean.TRUE));
        System.out.println("Below threshold: " + partitions.get(Boolean.FALSE));
        System.out.println("Empty input creates both partitions: "
                + emptyPartitions.keySet());
    }
}
