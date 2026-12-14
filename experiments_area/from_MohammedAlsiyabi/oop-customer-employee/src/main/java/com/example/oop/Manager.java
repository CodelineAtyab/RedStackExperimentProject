package com.example.oop;

public class Manager extends Employee implements ManagerDuties {
    private final String teamName;

    public Manager(String id, String name, double monthlySalary, String teamName) {
        super(id, name, monthlySalary);
        this.teamName = teamName;
    }

    @Override
    public String getRole() {
        return "Manager";
    }

    @Override
    public void approveLeave(String employeeName) {
        System.out.println("Leave approved for " + employeeName + " by " + getName());
    }

    @Override
    public String writeReport() {
        return "Manager report: " + getName() + " leads " + teamName + ", monthly pay: " + calculateMonthlyPay();
    }
}