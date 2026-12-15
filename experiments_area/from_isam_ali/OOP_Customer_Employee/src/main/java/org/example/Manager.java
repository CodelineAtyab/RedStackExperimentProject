package org.example;

// A Manager IS-A Employee (one parent class, inherited chain: Manager -> Employee -> Person)
// and CAN-DO manager duties (implements ManagerDuties, which itself extends Reportable).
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
