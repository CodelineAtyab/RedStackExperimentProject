package org.example;

public class Employee extends Person implements Payable, Notifiable, Reportable{
    public String getRole(){
        return "Employee";
    }
    double monthlySalary;

    public Employee(String id, String name, double monthlySalary) {
        super(id, name);
        this.monthlySalary = monthlySalary;
    }
    public double calculateMonthlyPay(){
        return monthlySalary;
    }
    @Override
    public void notify(String msg) {
        System.out.println("[to " + name + "] " + msg);
    }
    public String writeReport(){
        return "Work report by " + name;
    }
}
