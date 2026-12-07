package com.redstack.swaggerjpaoracle.service;

import com.redstack.swaggerjpaoracle.model.Customer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;

@Service
public class CustomerService {

    private ArrayList<Customer> customers = new ArrayList<>();

    private HashMap<String, String> customerIds = new HashMap<>();

    public CustomerService() {

        Customer customer1 = new Customer();
        customer1.setId("C001");
        customer1.setName("Customer One");

        Customer customer2 = new Customer();
        customer2.setId("C002");
        customer2.setName("Customer Two");

        customers.add(customer1);
        customers.add(customer2);

        // Link usernames to customer IDs
        customerIds.put("customer1", "C001");
        customerIds.put("customer2", "C002");
    }

    // Get customer ID from username
    public String getCustomerIdByUsername(String username) {

        return customerIds.get(username);
    }

    // Get all customers
    public ArrayList<Customer> getAllCustomers() {

        return customers;
    }

    // Get customer by ID
    public Customer getSpecificCustomer(String id) {

        for (Customer customer : customers) {

            if (customer.getId().equals(id)) {
                return customer;
            }
        }

        return null;
    }

    // Add customer
    public void addCustomer(Customer customer) {

        customers.add(customer);
    }

    // Update customer
    public void updateCustomer(Customer updatedCustomer) {

        for (int i = 0; i < customers.size(); i++) {

            if (customers.get(i).getId().equals(updatedCustomer.getId())) {

                customers.set(i, updatedCustomer);
                return;
            }
        }
    }

    // Delete customer
    public void deleteCustomer(String id) {

        customers.removeIf(customer ->
                customer.getId().equals(id));
    }
}