package org.example.oop;

import java.util.List;

public class Main {
	public static void main(String[] args) {
		Customer customer = new Customer("c-1", "Salma");
		Employee employee = new Employee("e-1", "Khalid", 650.0);
		Manager manager = new Manager("m-1", "Aisha", 1200.0);

		List<Person> people = List.of(customer, employee, manager);
		for (Person person : people) {
			person.introduce();
		}

		List<Payable> payableStaff = List.of(employee, manager);
		for (Payable p: payableStaff) {
				System.out.println(p.getName() + " monthly pay: " + p.calculateMonthlyPay());
		}

		List<Notifiable> notifiables = List.of(customer, employee, manager);
		for (Notifiable notifiable : notifiables) {
			notifiable.notify("Shop closes early today");
		}

		System.out.println(employee.writeReport());
		manager.approveLeave(employee.getName());
	}
}