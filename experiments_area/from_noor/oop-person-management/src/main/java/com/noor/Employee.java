package com.noor;

public class Employee extends Person implements Payable, Notifiable, Reportable {

    protected double salary;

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
        System.out.println(name + ": " + message);
    }

    @Override
    public String writeReport() {
        return "Report by " + name;
    }
}