package org.redstack;
import java.util.List;
//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
        public static void main(String[] args) {
            Customer customer = new Customer("C001", "Salma");
            Employee employee = new Employee("E001", "Khalid", 650.0);
            Manager manager = new Manager("M001", "Aisha", 1200.0);

            List<Person> people = List.of(customer, employee, manager);

            for (Person person : people) {
                person.introduce();
                System.out.println(" | role: " + person.getRole());
            }

            List<Payable> payablePeople = List.of(employee, manager);
            List<String> payableNames = List.of(employee.getName(), manager.getName());

            for (int i = 0; i < payablePeople.size(); i++) {
                System.out.println(payableNames.get(i) + " monthly pay: " + payablePeople.get(i).calculateMonthlyPay());
            }

            List<Notifiable> notifiablePeople = List.of(customer, employee, manager);

            for (Notifiable person : notifiablePeople) {
                person.notify("Shop closes early today");
            }

            manager.approveLeave(employee.getName());

            System.out.println(employee.writeReport());
            System.out.println(manager.writeReport());
        }
}