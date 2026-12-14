package com.redstack.oop;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        Customer customer = new Customer("C001", "Salma");
        Employee employee = new Employee("E001", "Khalid", 650);
        Manager manager = new Manager("M001", "Aisha", 1200);

        // List of people
        List<Person> people = List.of(customer, employee, manager);

        for (Person person : people) {
            person.introduce();
            System.out.println("Role: " + person.getRole());
        }

        // List of payable people
        List<Payable> payablePeople = List.of(employee, manager);

        for (Payable payable : payablePeople) {
            System.out.println("Monthly pay: " + payable.calculateMonthlyPay());
        }

        // List of notifiable people
        List<Notifiable> notifiablePeople = List.of(customer, employee, manager);

        for (Notifiable notifiable : notifiablePeople) {
            notifiable.notify("Shop closes early today");
        }

        // Employee report and manager duties
        System.out.println(employee.writeReport());
        manager.approveLeave(employee.getName());
    }
}