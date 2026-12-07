package org.example;

import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        
        Customer salma = new Customer("c1", "Salma");
        Employee khalid = new Employee("e1", "Khalid", 650.0);
        Manager aisha = new Manager("m1", "Aisha", 1200.0);

        // All three are Person: every object here IS-A Person, regardless of what else it can do.
        List<Person> people = new ArrayList<>();
        people.add(salma);
        people.add(khalid);
        people.add(aisha);

        for (Person person : people) {
            person.introduce();
            System.out.println("role: " + person.getRole());
        }

        // Only the two that implement Payable go in here - a Customer cannot be paid a salary,
        // so Customer does not implement Payable and cannot go in this list.
        List<Payable> payables = new ArrayList<>();
        payables.add(khalid);
        payables.add(aisha);

        for (Payable payable : payables) {
            // Every Payable here also happens to be a Person, so we can still read its name.
            Person person = (Person) payable;
            System.out.println(person.getName() + " monthly pay: " + payable.calculateMonthlyPay());
        }

        // All three implement Notifiable, so all three can go in this list.
        List<Notifiable> notifiables = new ArrayList<>();
        notifiables.add(salma);
        notifiables.add(khalid);
        notifiables.add(aisha);

        for (Notifiable notifiable : notifiables) {
            notifiable.notify("Shop closes early today");
        }

        // Only Manager has ManagerDuties.
        aisha.approveLeave("Khalid");
    }
}
