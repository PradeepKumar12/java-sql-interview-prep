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
 * Problem: Partition valid employees into active and inactive groups.
 * Approach: Filter missing records/departments/names and invalid salaries, then partition with one boolean stream.
 * Time: O(n) time.
 * Space: O(n) for both output lists.
 */
public final class P124_PartitionActiveEmployeesUsingStream {
    private P124_PartitionActiveEmployeesUsingStream() {
    }

    public static Map<Boolean, List<Employee>> partitionActiveEmployees(
            List<Employee> employees) {
        if (employees == null || employees.isEmpty()) {
                Map<Boolean, List<Employee>> empty =
                        new LinkedHashMap<Boolean, List<Employee>>();
                empty.put(true, Collections.<Employee>emptyList());
                empty.put(false, Collections.<Employee>emptyList());
                return Collections.unmodifiableMap(empty);
        }

        Map<Boolean, List<Employee>> partition = employees.stream()
                .filter(employee -> employee != null)
                .filter(employee -> employee.getDepartment() != null)
                .filter(employee -> employee.getDepartment().getName() != null)
                .filter(employee -> !employee.getDepartment().getName().trim().isEmpty())
                .filter(employee -> Double.isFinite(employee.getSalary()))
                .collect(Collectors.partitioningBy(Employee::isActive));
        return Collections.unmodifiableMap(partition);
    }

    private static void printPartition(Map<Boolean, List<Employee>> partition) {
        System.out.println("true=" + partition.get(true));
        System.out.println("false=" + partition.get(false));
    }

    public static void main(String[] args) {
        System.out.println("Shared data partition:");
        printPartition(partitionActiveEmployees(EmployeeData.getEmployees()));
        System.out.println("Empty input:");
        printPartition(partitionActiveEmployees(Collections.<Employee>emptyList()));
        System.out.println("Null input:");
        printPartition(partitionActiveEmployees(null));

        List<Employee> oneActive = new ArrayList<Employee>();
        oneActive.add(EmployeeData.getEmployees().get(0));
        oneActive.add(null);
        System.out.println("One-active/null edge:");
        printPartition(partitionActiveEmployees(oneActive));
    }
}
