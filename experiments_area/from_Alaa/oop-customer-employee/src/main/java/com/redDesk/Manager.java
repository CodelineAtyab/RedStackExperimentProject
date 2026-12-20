package com.redDesk;

public class Manager extends Employee implements ManagerDuties {

    public Manager(int id, String name, double salary) {
        super(id, name, salary);
    }

    @Override
    public String getRole() {
        return "Manager";
    }

    @Override
    public void approveLeave(String employeeName) {
        System.out.println("Manager " + getName() + " approved leave for " + employeeName);
    }
}