package com.redstack.employees.service;

import com.redstack.employees.Customer;
import org.springframework.stereotype.Service;


import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class CustomerService {

    private List<Customer> customers = new ArrayList<>();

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