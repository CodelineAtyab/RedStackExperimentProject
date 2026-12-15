package com.reddesk.oop;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        Customer customer = new Customer("C-1", "Salma");
        Employee employee = new Employee("E-1", "Khalid", 650.0);
        Manager manager = new Manager("M-1", "Aisha", 1200.0);

        List<Person> people = List.of(customer, employee, manager);
        for (Person person : people) {
            person.introduce();
            System.out.println("Role: " + person.getRole());
        }

        List<Payable> payables = List.of(employee, manager);
        for (Payable payable : payables) {
            Person person = (Person) payable;
            System.out.println(person.getName() + " monthly pay: " + payable.calculateMonthlyPay());
        }

        List<Notifiable> notifiables = List.of(customer, employee, manager);
        for (Notifiable notifiable : notifiables) {
            notifiable.notify("Shop closes early today");
        }

        manager.approveLeave(employee.getName());
        System.out.println(manager.writeReport());
    }
}
