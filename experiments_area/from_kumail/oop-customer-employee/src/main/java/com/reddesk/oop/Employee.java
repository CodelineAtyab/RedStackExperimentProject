package com.reddesk.oop;

public class Employee extends Person implements Payable, Notifiable, Reportable {

    private final double monthlySalary;

    public Employee(String id, String name, double monthlySalary) {
        super(id, name);
        this.monthlySalary = monthlySalary;
    }

    @Override
    public String getRole() {
        return "Employee";
    }

    @Override
    public double calculateMonthlyPay() {
        return monthlySalary;
    }

    @Override
    public void notify(String message) {
        System.out.println("[to " + name + "] " + message);
    }

    @Override
    public String writeReport() {
        return "Work report from " + name;
    }
}
