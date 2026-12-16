package com.example.SwaggerUI.service;

import com.example.SwaggerUI.model.Customer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CustomerService {

    private List<Customer> customers = new ArrayList<>();
    private Map<String, String> customerIdsByUsername = new HashMap<>();

    private int nextId = 1;

    public CustomerService() {

        customers.add(new Customer("C001", "Aya"));
        customers.add(new Customer("C002", "Sara"));

        customerIdsByUsername.put("customer1", "C001");
        customerIdsByUsername.put("customer2", "C002");
    }

    public String getCustomerIdByUsername(String username) {
        return customerIdsByUsername.get(username);
    }

    public Customer addCustomer(Customer customer) {
        customer.setId("c" + nextId);
        nextId++;

        customers.add(customer);
        return customer;
    }

    public List<Customer> getAllCustomers() {
        return customers;
    }

    public Customer getCustomerById(String id) {
        for (Customer customer : customers) {
            if (customer.getId().equals(id)) {
                return customer;
            }
        }

        return null;
    }

    public Customer updateCustomer(String id, Customer updatedCustomer) {
        Customer customer = getCustomerById(id);

        if (customer != null) {
            customer.setName(updatedCustomer.getName());
            return customer;
        }

        return null;
    }

    public boolean deleteCustomer(String id) {
        Customer customer = getCustomerById(id);

        if (customer != null) {
            customers.remove(customer);
            return true;
        }

        return false;
    }
}
