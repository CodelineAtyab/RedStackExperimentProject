package com.redDesk;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        Customer customer = new Customer(1, "Sara");
        Employee employee = new Employee(2, "Ahmed", 800);
        Manager manager = new Manager(3, "Alaa", 1200);


        // List of people
        System.out.println("----People----");

        List<Person> people = List.of(customer, employee, manager);

        for (Person person : people) {
            person.introduce();
            System.out.println("Role: " + person.getRole());
        }

        // List of payable people
        System.out.println("----Monthly Pay----");
        List<Payable> payablePeople = List.of(employee, manager);
        for (Payable payable : payablePeople) {
            System.out.println("Monthly pay: " + payable.calculateMonthlyPay());
        }

        // List of notifiable people
        System.out.println("----Notifications----");
        List<Notifiable> notifiablePeople = List.of(customer, employee, manager);

        for (Notifiable person : notifiablePeople) {
            person.notify("Shop closes early today");
        }

        // Work reports
        System.out.println("----Reports----");
        System.out.println(employee.writeReport());
        System.out.println(manager.writeReport());

        // Manager duties
        System.out.println("----Manager Duties----");
        manager.approveLeave(employee.getName());
    }
}