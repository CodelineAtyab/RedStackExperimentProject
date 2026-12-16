package com.example.oop;

public class Employee extends Person implements Payable, Notifiable, Reportable {

    private double salary;

    public Employee(String id, String name, double salary) {
        super(id, name);
        this.salary = salary;
    }

    @Override
    public String getRole() {
        return "Employee";
    }

    @Override
    public double calculateMonthlyPay() {
        return salary;
    }

    @Override
    public void notify(String message) {
        System.out.println("[to " + getName() + "] " + message);
    }

    @Override
    public String writeReport() {
        return "Report written by " + getName();
    }
}


//inherite form the person