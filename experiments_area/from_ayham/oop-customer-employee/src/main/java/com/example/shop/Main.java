package com.example.shop;

import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Customer customer = new Customer(1, "Salma");
        Employee employee = new Employee(2, "Khalid", 650.0);
        Manager manager = new Manager(3, "Aisha", 1200.0);

        List<Person> people = Arrays.asList(customer, employee, manager);
        for (Person person : people) {
            person.introduce();
            System.out.println(" | role: " + person.getRole());
        }

        List<Payable> payablePeople = Arrays.asList(employee, manager);
        for (Payable payable : payablePeople) {
            Person person = (Person) payable;
            System.out.println(person.getName() + " monthly pay: "
                    + payable.calculateMonthlyPay());
        }

        List<Notifiable> recipients = Arrays.asList(customer, employee, manager);
        for (Notifiable recipient : recipients) {
            recipient.notify("Shop closes early today");
        }

        manager.approveLeave(employee.getName());
    }
}
