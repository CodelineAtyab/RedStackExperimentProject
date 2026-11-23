package com.employee.api;

import com.employee.api.models.Employee;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class StreamPractice {
    public static void main(String[] args) {
        ArrayList<Employee> employees = new ArrayList<>();
        employees.add(new Employee("1", "Sara", "Developer"));
        employees.add(new Employee("2", "Ali", "Developer"));
        employees.add(new Employee("3", "Noor", "Designer"));

        // Task 1: filter
        System.out.println("--- Task 1: developers ---");
        employees.stream()
                .filter(e -> e.role.equals("Developer"))
                .forEach(e -> System.out.println(e.name));

        // Task 2: map
        System.out.println("--- Task 2: all names ---");
        List<String> names = employees.stream()
                .map(e -> e.name)
                .collect(Collectors.toList());
        System.out.println(names);

        // Task 3: filter then map
        System.out.println("--- Task 3: developer names ---");
        List<String> developerNames = employees.stream()
                .filter(e -> e.role.equals("Developer"))
                .map(e -> e.name)
                .collect(Collectors.toList());
        System.out.println(developerNames);

        // Task 4: filter + findFirst
        System.out.println("--- Task 4: find by id ---");
        printEmployeeById(employees, "2");
        printEmployeeById(employees, "99");
    }

    private static void printEmployeeById(List<Employee> employees, String id) {
        Optional<Employee> found = employees.stream()
                .filter(e -> e.id.equals(id))
                .findFirst();

        if (found.isPresent()) {
            System.out.println("id " + id + " -> " + found.get().name);
        } else {
            System.out.println("id " + id + " -> not found");
        }
    }
}
