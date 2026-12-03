package com.RedStack.DeskAPIs.service;

import com.RedStack.DeskAPIs.model.Customer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class CustomerService {
    private final ArrayList<Customer> customers = new ArrayList<>();

    public Customer registerCustomer(String name) {
        String id = "c" + (customers.size()+1);
        Customer customer = new Customer(id, name);
        customers.add(customer);
        return customer;
    }

    public Customer getSpecificCustomer(String id) {
        for (Customer customer : customers) {
            if (customer.id.equals(id)) {
                return customer;
            }
        }
        return null;
    }

    public ArrayList<Customer> getAllCustomers() {
        return customers;
    }

    public boolean customerExists(String customerId) {
        for (Customer customer : customers) {
            if (customer.id.equals(customerId)) {
                return true;
            }
        }
        return false;
    }
}
