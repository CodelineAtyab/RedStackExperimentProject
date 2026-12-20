package com.example.CustomerIdHeader.service;


import com.example.CustomerIdHeader.model.Customer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CustomerService {

    private List<Customer> customers = new ArrayList<>();
    private int nextId = 1;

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
