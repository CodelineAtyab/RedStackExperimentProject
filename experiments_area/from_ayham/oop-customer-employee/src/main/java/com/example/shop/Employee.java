package com.example.shop;

public class Employee extends Person implements Payable, Notifiable, Reportable {
    private final double monthlyPay;

    public Employee(int id, String name, double monthlyPay) {
        super(id, name);
        this.monthlyPay = monthlyPay;
    }

    @Override
    public String getRole() {
        return "Employee";
    }

    @Override
    public double calculateMonthlyPay() {
        return monthlyPay;
    }

    @Override
    public void notify(String message) {
        System.out.println("[to " + getName() + "] " + message);
    }

    @Override
    public String writeReport() {
        return "Work report for " + getName();
    }
}
