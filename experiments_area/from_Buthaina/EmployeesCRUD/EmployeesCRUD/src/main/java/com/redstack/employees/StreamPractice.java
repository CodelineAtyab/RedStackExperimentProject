package com.redstack.employees;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
public class StreamPractice {

    record PracticeEmployee(String id, String name, String role) {}

    public static void main(String[] args) {

        List<PracticeEmployee> employees = new ArrayList<>();

        employees.add(new PracticeEmployee("1", "Sara", "Developer"));
        employees.add(new PracticeEmployee("2", "Ali", "Developer"));
        employees.add(new PracticeEmployee("3", "Noor", "Manager"));

        // Task 1
        System.out.println("--- Task 1: Developers ---");

        List<PracticeEmployee> developers = employees.stream()
                .filter(employee -> employee.role().equals("Developer"))
                .toList();

        System.out.println(developers);

        // Task 2
        System.out.println("--- Task 2: Employee names ---");

        List<String> names = employees.stream()
                .map(employee -> employee.name())
                .toList();

        System.out.println(names);

        // Task 3
        System.out.println("--- Task 3: Developer names ---");

        List<String> developerNames = employees.stream()
                .filter(employee -> employee.role().equals("Developer"))
                .map(employee -> employee.name())
                .toList();

        System.out.println(developerNames);
        System.out.println("--- Task 4: Find employee by ID ---");

        Optional<PracticeEmployee> found = employees.stream()
                .filter(employee -> employee.id().equals("2"))
                .findFirst();

        if (found.isPresent()) {
            System.out.println("Employee found: " + found.get().name());
        } else {
            System.out.println("Employee not found");
        }

        Optional<PracticeEmployee> missing = employees.stream()
                .filter(employee -> employee.id().equals("99"))
                .findFirst();

        if (missing.isPresent()) {
            System.out.println("Employee found: " + missing.get().name());
        } else {
            System.out.println("Employee not found");
        }
    }
}