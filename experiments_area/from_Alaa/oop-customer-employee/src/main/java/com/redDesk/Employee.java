package com.redDesk;

public class Employee extends Person implements Payable, Notifiable, Reportable {private double salary;

    public Employee(int id, String name, double salary) {
        super(id, name);
        this.salary = salary;
    }

    @Override
    public String getRole() {
        return "Employee";
    }

    @Override
    public double calculateMonthlyPay() {
        return this.salary;
    }

    @Override
    public void notify(String message) {
        System.out.println("Employee " + getName() + " received: " + message);
    }

    @Override
    public String writeReport() {
        return "Work report written by " + getName();
    }
}