package com.abdullah.shop;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        Customer customer = new Customer("C01", "Salma");
        Employee employee = new Employee("E01", "Khalid", 650);
        Manager manager = new Manager("E02", "Aisha", 1200);

        List<Person> people = List.of(customer, employee, manager);
        for (Person person : people) {
            person.introduce();
            System.out.println(" | role: " + person.getRole());
        }

        List<Payable> payroll = List.of(employee, manager);
        for (Payable payable : payroll) {
            System.out.println("Monthly pay: " + payable.calculateMonthlyPay());
        }

        List<Notifiable> recipients = List.of(customer, employee, manager);
        for (Notifiable recipient : recipients) {
            recipient.notify("Shop closes early today");
        }

        customer.placeOrder("a notebook");
        ManagerDuties duties = manager;
        System.out.println(duties.writeReport());
        duties.approveLeave(employee.getName());
    }
}
