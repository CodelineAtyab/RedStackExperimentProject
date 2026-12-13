package com.service;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        Customer customer = new Customer("1", "Salma");
        Employee employee = new Employee("2", "Khalid", 650);
        Manager manager = new Manager("3", "Aisha", 1200);

        // Introduce all people and display their roles
        List<Person> people = List.of(customer, employee, manager);

        for (Person person : people) {

            person.introduce();
            System.out.println(" | role: " + person.getRole());
        }

        // Display monthly pay
        List<Payable> payablePeople = List.of(employee, manager);

        for (Payable payable : payablePeople) {

            Employee paidEmployee = (Employee) payable;

            System.out.println(paidEmployee.getName() + " monthly pay: " + payable.calculateMonthlyPay());
        }

        // Send notification
        List<Notifiable> notifiablePeople = List.of(customer);

        for (Notifiable notifiable : notifiablePeople) {

            notifiable.notify("Shop closes early today");
        }

        // Approve employee leave
        manager.approveLeave("Khalid");
    }
}