package com.example.ServiceLayer;

import java.util.ArrayList;
import java.util.List;

public class StreamPractice {

    public static void main(String[] args) {

        List<StreamEmployee> employees = new ArrayList<>();

        employees.add(new StreamEmployee("1", "Sara", "Developer"));
        employees.add(new StreamEmployee("2", "Ali", "Developer"));
        employees.add(new StreamEmployee("3", "Noor", "Designer"));

        // Filter developers
        System.out.println("--- Developers ---");

        employees.stream()
                .filter(employee -> employee.getRole().equals("Developer"))
                .forEach(System.out::println);

        //Map employees to names
        System.out.println("--- Employee names ---");

        List<String> names = employees.stream()
                .map(employee -> employee.getName())
                .toList();

        System.out.println(names);

        // Developer names
        System.out.println("--- Developer names ---");

        List<String> developerNames = employees.stream()
                .filter(employee -> employee.getRole().equals("Developer"))
                .map(employee -> employee.getName())
                .toList();

        System.out.println(developerNames);

        // Find employee by ID
        System.out.println("---Find employee ---");

        StreamEmployee found = employees.stream()
                .filter(employee -> employee.getId().equals("2"))
                .findFirst()
                .orElse(null);

        if (found != null) {
            System.out.println(found);
        } else {
            System.out.println("Employee not found");
        }

        StreamEmployee notFound = employees.stream()
                .filter(employee -> employee.getId().equals("99"))
                .findFirst()
                .orElse(null);

        if (notFound != null) {
            System.out.println(notFound);
        } else {
            System.out.println("Employee not found");
        }
    }
}

// Second class in the same file
class StreamEmployee {

    private String id;
    private String name;
    private String role;

    public StreamEmployee(String id, String name, String role) {
        this.id = id;
        this.name = name;
        this.role = role;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getRole() {
        return role;
    }

    @Override
    public String toString() {
        return name;
    }
}
