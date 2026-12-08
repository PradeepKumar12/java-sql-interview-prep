package java8.datetimeapi;

import common.data.EmployeeData;
import common.model.Employee;

import java.time.LocalDate;
import java.time.Period;
import java.util.Optional;

/*
 * Problem: Calculate completed calendar experience for employees.
 * Approach: Split the elapsed interval with Period; the joining date is exclusive.
 * Time: O(1) per employee. Space: O(1) auxiliary space per result.
 */
public final class P130_EmployeeExperience {
    private P130_EmployeeExperience() {
    }

    public static void main(String[] args) {
        LocalDate asOfDate = LocalDate.of(2024, 2, 29);
        System.out.println("Employee experience as of " + asOfDate
                + " (calendar years, months, and remaining days):");

        for (Employee employee : EmployeeData.getEmployees()) {
            Optional<Period> experience = calculateExperience(employee.getJoiningDate(), asOfDate);
            if (experience.isPresent()) {
                System.out.println(employee.getName() + " (ID " + employee.getId() + "): "
                        + format(experience.get()));
            } else {
                System.out.println(employee.getName() + " (ID " + employee.getId()
                        + "): unavailable (joining date missing or after as-of date)");
            }
        }

        System.out.println("Same-date boundary: "
                + formatExperience(calculateExperience(LocalDate.of(2024, 2, 29), asOfDate)));
        System.out.println("Leap-day joining boundary: "
                + formatExperience(calculateExperience(LocalDate.of(2020, 2, 29),
                LocalDate.of(2021, 2, 28))));
        System.out.println("Null-date boundary: "
                + formatExperience(calculateExperience(null, asOfDate)));
        System.out.println("Future joining-date boundary: "
                + (calculateExperience(LocalDate.of(2024, 3, 1), asOfDate).isPresent()
                ? "unexpectedly accepted" : "rejected"));
        System.out.println("End-of-month calendar interval: "
                + formatExperience(calculateExperience(LocalDate.of(2024, 1, 31),
                LocalDate.of(2024, 2, 29))));
    }

    private static Optional<Period> calculateExperience(LocalDate joiningDate, LocalDate asOfDate) {
        if (joiningDate == null || asOfDate == null || asOfDate.isBefore(joiningDate)) {
            return Optional.empty();
        }
        // Period uses calendar arithmetic, not an approximate number of 365-day years.
        return Optional.of(Period.between(joiningDate, asOfDate));
    }

    private static String format(Period period) {
        return unit(period.getYears(), "year") + ", " + unit(period.getMonths(), "month")
                + ", " + unit(period.getDays(), "day");
    }

    private static String unit(int amount, String name) {
        return amount + " " + name + (amount == 1 ? "" : "s");
    }

    private static String formatExperience(Optional<Period> experience) {
        return experience.isPresent() ? format(experience.get()) : "unavailable";
    }
}
