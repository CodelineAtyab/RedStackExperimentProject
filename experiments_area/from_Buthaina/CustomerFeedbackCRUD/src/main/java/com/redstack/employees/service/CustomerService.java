package com.redstack.employees.service;

import com.redstack.employees.Customer;
import org.springframework.stereotype.Service;


import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class CustomerService {

    private List<Customer> customers = new ArrayList<>();
    public CustomerService() {

        Customer customer1 = new Customer();
        customer1.setId("C001");
        customer1.setName("Customer One");
        customers.add(customer1);

        Customer customer2 = new Customer();
        customer2.setId("C002");
        customer2.setName("Customer Two");
        customers.add(customer2);
    }

    // Add customer
    public Customer addCustomer(Customer customer) {
        customers.add(customer);
        return customer;
    }

    // Get all customers
    public List<Customer> getAllCustomers() {
        return customers;
    }

    // Get customer by ID
    public Customer getCustomerById(String id) {
        for (Customer customer : customers) {
            if (Objects.equals(customer.getId(), id)) {
                return customer;
            }
        }
        return null;
    }

    // Update customer
    public Customer updateCustomer(String id, Customer updatedCustomer) {
        Customer customer = getCustomerById(id);

        if (customer != null) {
            customer.setName(updatedCustomer.getName());
        }

        return customer;
    }

    // Delete customer
    public boolean deleteCustomer(String id) {
        return customers.removeIf(
                customer -> Objects.equals(customer.getId(), id));
    }
}