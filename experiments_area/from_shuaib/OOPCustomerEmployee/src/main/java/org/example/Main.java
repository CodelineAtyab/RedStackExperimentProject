package org.example;
import org.example.shop.*;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        Customer salma = new Customer("c1", "Salma");
        Employee khalid = new Employee("e1", "Khalid", 650.0);
        Manager aisha = new Manager("m1", "Aisha", 1200.0);

        //
        List<Person> people = List.of(salma, khalid, aisha);
        for (Person p : people) {
            p.introduce();
            System.out.println(" | role: " + p.getRole());
        }

        List<Payable> payables = List.of(khalid, aisha);
        for (Payable p : payables) {
            System.out.println(((Person) p).getName() + " monthly pay: " + p.calculateMonthlyPay());
        }

        List<Notifiable> notifiables = List.of(salma, khalid, aisha);
        for (Notifiable n : notifiables) {
            n.notify("Shop closes early today");
        }

        aisha.approveLeave(khalid.getName());
    }
}