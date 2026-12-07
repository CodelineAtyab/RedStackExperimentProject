
package shop;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        // Create objects
        Customer customer = new Customer("1", "Salma");
        Employee employee = new Employee("2", "Khalid");
        Manager manager = new Manager("3", "Aisha");

        // List of all people
        List<Person> people = List.of(customer, employee, manager);

        for (Person person : people) {
            person.introduce();
            System.out.println("role: " + person.getRole());
        }

        // List of payable people
        List<Payable> payablePeople = List.of(employee, manager);

        for (Payable person : payablePeople) {
            if (person instanceof Employee e) {
                System.out.println(e.name + " monthly pay: " + person.calculateMonthlyPay());
            }
        }

        // List of notifiable people
        List<Notifiable> notifiablePeople = List.of(customer, employee, manager);

        for (Notifiable person : notifiablePeople) {
            person.notify("Shop closes early today");
        }

        // Manager approves leave
        manager.approveLeave("Khalid");

        // Test report
        System.out.println(employee.writeReport());
    }
}
