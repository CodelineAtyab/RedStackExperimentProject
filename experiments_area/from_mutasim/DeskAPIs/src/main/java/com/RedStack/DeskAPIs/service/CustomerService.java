package com.RedStack.DeskAPIs.service;

import com.RedStack.DeskAPIs.model.Customer;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import java.util.ArrayList;

@Service
public class CustomerService {
    private final ArrayList<Customer> customers = new ArrayList<>();
    private int nextId = 1;

    @PostConstruct
    private void loadPracticeCustomers() {

        customers.add(new Customer("C001", "Customer One"));
        customers.add(new Customer("C002", "Customer Two"));
    }

    public Customer registerCustomer(String name) {
        String id = "c" + nextId++;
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

    public Customer updateCustomer(String id, String name) {
        Customer customer = getSpecificCustomer(id);
        if (customer == null) {
            return null;
        }
        customer.name = name;
        return customer;
    }

    public boolean deleteCustomer(String id) {
        Customer customer = getSpecificCustomer(id);
        if (customer == null) {
            return false;
        }
        return customers.remove(customer);
    }

    public void deleteAllCustomers() {
        customers.clear();
    }
}