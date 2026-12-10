package shop;

public class Manager extends Employee implements ManagerDuties {

    public Manager(String id, String name) {
        super(id, name);
    }

    @Override
    public void approveLeave(String employeeName) {
        System.out.println("Leave approved for " + employeeName + " by " + name);
    }


    @Override
    public String getRole() {
        return "Manager";
    }


    @Override
    public double calculateMonthlyPay() {
        return 1200.0;
    }

}
