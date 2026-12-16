package org.almuatsam.oop;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        Customer salma = new Customer("c-1", "Salma");
        Employee khalid = new Employee("e-1", "Khalid", 650.0);
        Manager aisha = new Manager("m-1", "Aisha", 1200.0);

        // Polymorphism 1: one list of the abstract type, each object answers in its own way.
        List<Person> people = List.of(salma, khalid, aisha);
        for (Person person : people) {
            person.introduce();
            System.out.println(" | role: " + person.getRole());
        }

        // Polymorphism 2: only the classes that can be paid.
        List<Payable> payables = List.of(khalid, aisha);
        for (Payable payable : payables) {
            Person owner = (Person) payable;
            System.out.println(owner.getName() + " monthly pay: " + payable.calculateMonthlyPay());
        }

        // Polymorphism 3: everyone who can receive a message.
        List<Notifiable> notifiables = List.of(salma, khalid, aisha);
        for (Notifiable notifiable : notifiables) {
            notifiable.notify("Shop closes early today");
        }

        // Manager responsibilities.
        aisha.approveLeave(khalid.getName());
        System.out.println(khalid.writeReport());
        System.out.println(aisha.writeReport());
    }
}
