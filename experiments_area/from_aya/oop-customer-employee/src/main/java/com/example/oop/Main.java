package com.example.oop;

import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        Customer customer = new Customer("C001", "Salma");
        Employee employee = new Employee("E001", "Khalid", 650.0);
        Manager manager = new Manager("M001", "Aisha", 1200.0);
        //people
        List<Person> people = new ArrayList<>();
        people.add(customer);
        people.add(employee);
        people.add(manager);

        for (Person person : people) {
            person.introduce();
            System.out.println("Role: " + person.getRole());
        }

        List<Payable> payablePeople = new ArrayList<>(); // list of people who receive a salary
        payablePeople.add(employee);
        payablePeople.add(manager);

        for (Payable payable : payablePeople) {
            Person person = (Person) payable;
            System.out.println(person.getName() + " monthly pay: " + payable.calculateMonthlyPay());
        }

        List<Notifiable> notifiablePeople = new ArrayList<>();// list of people who receive messages

        notifiablePeople.add(customer);
        notifiablePeople.add(employee);
        notifiablePeople.add(manager);

        for (Notifiable person : notifiablePeople) {
            person.notify("Shop closes early today");
        }

        // manager approves emp leave
        manager.approveLeave(employee.getName());
    }
}
