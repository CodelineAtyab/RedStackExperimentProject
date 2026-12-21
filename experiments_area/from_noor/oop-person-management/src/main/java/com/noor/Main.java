package com.noor;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        Customer customer = new Customer("C001", "Salma");
        Employee employee = new Employee("E001", "Khalid", 650);
        Manager manager = new Manager("M001", "Aisha", 1200);

        List<Person> people = List.of(customer, employee, manager);

        for (Person person : people) {
            person.introduce();
            System.out.println(person.getRole());
        }

        List<Payable> payables = List.of(employee, manager);

        for (Payable payable : payables) {
            System.out.println(payable.calculateMonthlyPay());
        }

        List<Notifiable> notifiables = List.of(customer, employee, manager);

        for (Notifiable notifiable : notifiables) {
            notifiable.notify("Shop closes early today");
        }

        manager.approveLeave("Khalid");
    }
}