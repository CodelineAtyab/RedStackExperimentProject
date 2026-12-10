package org.example;

// An Employee IS-A Person (extends, one class) and CAN-BE paid, notified, and write reports
// (implements, three interfaces - this is only safe because interfaces promise *what* exists,
// never *how*, so there is no clash the way there would be with two parent classes).
public class Employee extends Person implements Payable, Notifiable, Reportable {

    protected double monthlySalary;

    public Employee(String id, String name, double monthlySalary) {
        super(id, name);
        this.monthlySalary = monthlySalary;
    }

    @Override
    public String getRole() {
        return "Employee";
    }

    @Override
    public double calculateMonthlyPay() {
        return monthlySalary;
    }

    @Override
    public void notify(String message) {
        System.out.println("[to " + getName() + "] " + message);
    }

    @Override
    public String writeReport() {
        return getName() + "'s work report";
    }
}
