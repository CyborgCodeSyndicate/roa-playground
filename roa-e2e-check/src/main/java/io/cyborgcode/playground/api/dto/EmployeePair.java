package io.cyborgcode.playground.api.dto;

import java.util.List;
import java.util.UUID;

public record EmployeePair(Employee first, Employee second) {
    public static EmployeePair unique() {
        String id = UUID.randomUUID().toString().substring(0, 8);
        String given = "Roa" + id;
        return new EmployeePair(new Employee(given, "Able", id + "A"),
                new Employee(given, "Baker", id + "B"));
    }

    public List<Employee> employees() {
        return List.of(first, second);
    }

    public record Employee(String firstName, String lastName, String employeeId) {
        public String displayName() {
            return firstName + " " + lastName;
        }
    }
}
