package org.example;

public class Manager extends Employee implements ManagerDuties{
    public Manager(String id, String name, double monthlySalary) {
        super(id, name, monthlySalary);
    }
    public String getRole(){
        return "Manager";
    }
    @Override
    public void approveLeave(String employeeName) {
        System.out.println("Leave approved for " + employeeName + " by " + name);
    }
    public String writeReport(){
        return "Work report by " + name;
    }
}
