package org.example;

import java.util.ArrayList;
import java.util.List;
public class Main {
    public static void main(String[] args) {

        customer customer1 = new customer("C01", "Salma");
        employee employee1 = new employee("E01", "Khalid");
        manager manager1 = new manager("M01", "Aisha");


        // List of people
        List<person> people = new ArrayList<>();
        people.add(customer1);
        people.add(employee1);
        people.add(manager1);

        for (person p : people) {
            p.introduce();
            System.out.println("Role: " + p.getRole());
        }

        // List of payable people
        List<payable> payablePeople = new ArrayList<>();
        payablePeople.add(employee1);
        payablePeople.add(manager1);

        // Enhanced for loop:
        // the loop goes through each object in the payablePeople list one by one.
        // the variable p represents the current object as a Payable interface type.
        // both employee and manager implement the Payable interface,
        // so we can call calculateMonthlyPay() for both objects
        // without needing to know their specific class types.
        for (payable p : payablePeople) {
            System.out.println("Monthly pay: " + p.calculateMonthlyPay());
        }

        // List of notifiable people
        List<notifiable> notifiablePeople = new ArrayList<>();
        notifiablePeople.add(customer1);
        notifiablePeople.add(employee1);
        notifiablePeople.add(manager1);

        for (notifiable p : notifiablePeople) {
            p.notify("Shop closes early today");
        }

        manager1.approveLeave("Khalid");
    }
}