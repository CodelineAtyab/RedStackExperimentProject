package shop;

public class Employee extends Person implements Payable, Notifiable, Reportable {

    public Employee(String id, String name) {
        super(id, name);
    }

    @Override
    public String getRole() {
        return "Employee";
    }

    @Override
    public void notify(String message) {
        System.out.println("[to " + name + "] " + message);
    }

    @Override
    public double calculateMonthlyPay() {
        return 650.0;
    }

    @Override
    public String writeReport() {
        return "Employee completed the weekly report";
    }
}