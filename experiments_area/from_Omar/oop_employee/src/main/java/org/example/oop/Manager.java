package org.example.oop;

public class Manager extends Employee {

    public Manager(String id, String name, double monthlySalary) {
        super(id, name, monthlySalary);
    }

    @Override
    public String getRole() {
        return "Manager";
    }
}