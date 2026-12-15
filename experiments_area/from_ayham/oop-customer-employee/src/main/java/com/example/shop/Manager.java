package com.example.shop;

public class Manager extends Employee implements ManagerDuties {
    public Manager(int id, String name, double monthlyPay) {
        super(id, name, monthlyPay);
    }

    @Override
    public String getRole() {
        return "Manager";
    }

    @Override
    public void approveLeave(String employeeName) {
        System.out.println("Leave approved for " + employeeName + " by " + getName());
    }
}
