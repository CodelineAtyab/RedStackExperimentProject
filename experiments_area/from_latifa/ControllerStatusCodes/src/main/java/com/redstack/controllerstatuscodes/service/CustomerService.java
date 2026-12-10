package com.redstack.controllerstatuscodes.service;

import com.redstack.controllerstatuscodes.model.Customer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class CustomerService {

    private ArrayList<Customer> customersList = new ArrayList<>();

    public ArrayList<Customer> getAllCustomers() {
        return customersList;
    }

    public Customer getCustomerById(String id) {

        for (Customer customer : customersList) {
            if (customer.getId().equals(id)) {
                return customer;
            }
        }

        return null;
    }

    public Customer addCustomer(Customer customer) {
        customersList.add(customer);
        return customer;
    }

    public Customer updateCustomer(String id, String name) {

        Customer customer = getCustomerById(id);

        if (customer == null) {
            return null;
        }

        customer.setName(name);
        return customer;
    }

    public boolean deleteCustomer(String id) {

        Customer customer = getCustomerById(id);

        if (customer == null) {
            return false;
        }

        customersList.remove(customer);
        return true;
    }

    public void deleteAllCustomers() {
        customersList.clear();
    }
}