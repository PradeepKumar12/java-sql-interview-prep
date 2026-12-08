package common.data;

import common.model.Department;
import common.model.Employee;
import common.model.Project;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class EmployeeData {
    private EmployeeData() {
    }

    public static List<Employee> getEmployees() {
        Department engineering = new Department(1, "Engineering");
        Department sales = new Department(2, "Sales");
        Department hr = new Department(3, "HR");

        Project atlas = new Project(1, "Atlas");
        Project beacon = new Project(2, "Beacon");
        Project cloud = new Project(3, "Cloud");

        List<Employee> employees = new ArrayList<Employee>();
        employees.add(new Employee(1, "Aarav", 29, "Male", engineering, 75000.0, "Bengaluru",
                LocalDate.of(2020, 3, 15), true, projects(atlas, cloud)));
        employees.add(new Employee(2, "Diya", 26, "Female", engineering, 65000.0, "Pune",
                LocalDate.of(2022, 7, 1), true, projects(beacon)));
        employees.add(new Employee(3, "Kabir", 34, "Male", engineering, 75000.0, "Hyderabad",
                LocalDate.of(2018, 11, 20), false, projects(atlas)));
        employees.add(new Employee(4, "Meera", 31, "Female", sales, 60000.0, "Mumbai",
                LocalDate.of(2021, 5, 10), true, projects(beacon)));
        employees.add(new Employee(5, "Rohan", 28, "Male", sales, 60000.0, "Delhi",
                LocalDate.of(2019, 2, 12), true, projects(cloud)));
        employees.add(new Employee(6, "Sana", 25, "Female", sales, 55000.0, "Kolkata",
                LocalDate.of(2023, 8, 5), true, projects(atlas)));
        employees.add(new Employee(7, "Anil", 42, "Male", hr, 70000.0, "Chennai",
                LocalDate.of(2017, 1, 18), true, projects(cloud)));
        employees.add(new Employee(8, "Priya", 36, "Female", hr, 70000.0, "Pune",
                LocalDate.of(2020, 9, 22), false, projects(beacon)));
        employees.add(new Employee(9, "Vikram", 30, "Male", engineering, 65000.0, "Bengaluru",
                LocalDate.of(2022, 4, 4), true, projects(atlas, beacon)));
        employees.add(new Employee(10, "Neha", 27, "Female", hr, 58000.0, "Mumbai",
                LocalDate.of(2024, 1, 30), true, projects(cloud)));
        employees.add(new Employee(11, "Kabir", 35, "Male", sales, 75000.0, "Delhi",
                LocalDate.of(2019, 6, 14), true, projects(beacon)));
        employees.add(new Employee(12, "Isha", 24, "Female", engineering, 55000.0, "Pune",
                LocalDate.of(2023, 10, 2), true, Collections.<Project>emptyList()));
        return Collections.unmodifiableList(employees);
    }

    private static List<Project> projects(Project... projects) {
        List<Project> result = new ArrayList<Project>();
        Collections.addAll(result, projects);
        return result;
    }
}
