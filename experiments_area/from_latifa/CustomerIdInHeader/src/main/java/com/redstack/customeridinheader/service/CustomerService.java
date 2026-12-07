package com.redstack.customeridinheader.service;

import com.redstack.customeridinheader.model.Customer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class CustomerService {

    private ArrayList<Customer> customers = new ArrayList<>();

    public ArrayList<Customer> getAllCustomers() {
        return customers;
    }

    public Customer getSpecificCustomer(String id) {

        for (Customer customer : customers) {
            if (customer.getId().equals(id)) {
                return customer;
            }
        }

        return null;
    }

    public void addCustomer(Customer customer) {
        customers.add(customer);
    }

    public void updateCustomer(Customer updatedCustomer) {

        for (int i = 0; i < customers.size(); i++) {
            if (customers.get(i).getId().equals(updatedCustomer.getId())) {
                customers.set(i, updatedCustomer);
                return;
            }
        }
    }

    public void deleteCustomer(String id) {
        customers.removeIf(customer -> customer.getId().equals(id));
    }
}