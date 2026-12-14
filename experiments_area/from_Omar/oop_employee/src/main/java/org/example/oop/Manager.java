package org.example.oop;

public class Manager extends Employee implements ManagerDuties {
    public Manager(String id, String name, double monthlySalary) {
        super(id, name, monthlySalary);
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