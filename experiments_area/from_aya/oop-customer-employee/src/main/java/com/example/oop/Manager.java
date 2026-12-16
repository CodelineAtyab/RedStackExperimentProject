package com.example.oop;

public class Manager extends Employee implements ManagerDuties {

    public Manager(String id, String name, double salary) {
        super(id, name, salary);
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

//manager inherite methodes form the employee