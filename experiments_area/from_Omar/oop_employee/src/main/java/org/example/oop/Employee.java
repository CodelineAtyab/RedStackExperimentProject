package org.example.oop;

public class Employee extends Person implements Payable, Notifiable {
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
        System.out.println("[to " + getName() + "] " + message);
    }
}