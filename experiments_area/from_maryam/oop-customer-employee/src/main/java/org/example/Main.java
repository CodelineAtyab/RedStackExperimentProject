package org.example;

import java.util.ArrayList;
import java.util.List;
public class Main {
    public static void main(String[] args) {

        Customer customer1 = new Customer("C01", "Salma");
        Employee employee1 = new Employee("E01", "Khalid");
        Manager manager1 = new Manager("M01", "Aisha");


        // List of people
        List<Person> people = new ArrayList<>();
        people.add(customer1);
        people.add(employee1);
        people.add(manager1);

        for (Person p : people) {
            p.introduce();
            System.out.println("Role: " + p.getRole());
        }

        // List of payable people
        List<Payable> payablePeople = new ArrayList<>();
        payablePeople.add(employee1);
        payablePeople.add(manager1);

        // Enhanced for loop:
        // the loop goes through each object in the payablePeople list one by one.
        // the variable p represents the current object as a Payable interface type.
        // both employee and manager implement the Payable interface,
        // so we can call calculateMonthlyPay() for both objects
        // without needing to know their specific class types.
        for (Payable p : payablePeople) {
            System.out.println("Monthly pay: " + p.calculateMonthlyPay());
        }

        // List of notifiable people
        List<Notifiable> notifiablePeople = new ArrayList<>();
        notifiablePeople.add(customer1);
        notifiablePeople.add(employee1);
        notifiablePeople.add(manager1);

        for (Notifiable p : notifiablePeople) {
            p.notify("Shop closes early today");
        }

        manager1.approveLeave("Khalid");
    }
}