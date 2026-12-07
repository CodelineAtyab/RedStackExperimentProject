package com.example.oop;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        Customer customer = new Customer("C-1001", "Salma");
        Employee employee = new Employee("E-2001", "Khalid", 650.0);
        Manager manager = new Manager("M-3001", "Aisha", 1200.0, "Sales");

        List<Person> people = List.of(customer, employee, manager);
        for (Person person : people) {
            person.introduce();
            System.out.println(" | role: " + person.getRole());
        }

        List<Payable> payables = List.of(employee, manager);
        for (Payable payable : payables) {
            System.out.println(payable + " monthly pay: " + payable.calculateMonthlyPay());
        }

        List<Notifiable> notifiables = List.of(customer, employee, manager);
        for (Notifiable notifiable : notifiables) {
            notifiable.notify("Shop closes early today");
        }

        manager.approveLeave(employee.getName());
    }
}