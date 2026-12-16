package org.almuatsam.oop;

/** Manager is an Employee, so it inherits pay, notify and writeReport, and adds the manager duties. */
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
        System.out.println("Leave approved for " + employeeName + " by " + getName());
    }
}
