package org.example;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        Customer customer = new Customer("C1", "Sara");
        Employee employee = new Employee("E1", "Khalid", 700);
        Manager manager = new Manager("M1", "Aisha", 1000);

        List<Person> people = List.of(customer, employee, manager);
        for (Person person : people) {
            person.introduce();
            System.out.println(person.getRole());
        }

        List<Payable> staff = List.of(employee, manager);
        for (Payable member : staff) {
            System.out.println("Monthly pay: " + member.calculateMonthlyPay());
        }

        List<Notifiable> recipients = List.of(customer, employee, manager);
        for (Notifiable recipient : recipients) {
            recipient.notify("Shop closes early today");
        }

        manager.approveLeave("Khalid");
    }
}