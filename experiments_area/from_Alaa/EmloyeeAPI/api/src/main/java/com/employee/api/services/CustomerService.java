package com.employee.api.services;

import com.employee.api.models.Customer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class CustomerService {

    private final ArrayList<Customer> listOfCustomers = new ArrayList<>();

    // Get all customers
    public ArrayList<Customer> getAllCustomers() {
        return listOfCustomers;
    }

    // Get customer by ID
    public Customer getSpecificCustomer(String id) {
        for (Customer customer : listOfCustomers) {
            if (customer.id.equals(id)) {
                return customer;
            }
        }
        return null;
    }

    // Add customer
    public Customer registerCustomer(Customer customer) {
        listOfCustomers.add(customer);
        return customer;
    }

    // Update customer
    public Customer updateCustomer(String id, Customer updatedCustomer) {
        Customer customer = getSpecificCustomer(id);
        if (customer != null) {
            customer.name = updatedCustomer.name;
        }
        return customer;
    }

    // Delete customer
    public Customer deleteCustomer(String id) {
        Customer customer = getSpecificCustomer(id);
        if (customer != null) {
            listOfCustomers.remove(customer);
        }
        return customer;
    }

    // Check if customer exists
    public boolean customerExists(String id) {
        return getSpecificCustomer(id) != null;
    }
}