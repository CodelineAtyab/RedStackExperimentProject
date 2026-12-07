package org.example;

public class manager extends employee implements managerduties {

    public manager(String id, String name) {
        super(id, name);
    }

    @Override
    public String getRole() {
        return "Manager";
    }

    @Override
    public double calculateMonthlyPay() {
        return 1200.0;
    }

    @Override
    public String writeReport() {
        return "Manager report by " + getName();
    }

    @Override
    public void approveLeave(String employeeName) {
        System.out.println("Leave approved for " + employeeName + " by " + getName());
    }
}