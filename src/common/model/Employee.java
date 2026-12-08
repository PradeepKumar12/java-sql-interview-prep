package common.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Employee {
    private final int id;
    private final String name;
    private final int age;
    private final String gender;
    private final Department department;
    private final double salary;
    private final String city;
    private final LocalDate joiningDate;
    private final boolean active;
    private final List<Project> projects;

    public Employee(int id, String name, int age, String gender, Department department,
                    double salary, String city, LocalDate joiningDate, boolean active,
                    List<Project> projects) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.department = department;
        this.salary = salary;
        this.city = city;
        this.joiningDate = joiningDate;
        this.active = active;
        this.projects = projects == null
                ? Collections.<Project>emptyList()
                : Collections.unmodifiableList(new ArrayList<Project>(projects));
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getGender() { return gender; }
    public Department getDepartment() { return department; }
    public double getSalary() { return salary; }
    public String getCity() { return city; }
    public LocalDate getJoiningDate() { return joiningDate; }
    public boolean isActive() { return active; }
    public List<Project> getProjects() { return projects; }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Employee)) {
            return false;
        }
        Employee that = (Employee) object;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return name;
    }
}
