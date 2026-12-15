package com.SpringCustomer.feedback.services;

import com.SpringCustomer.feedback.models.Customer;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Optional;

@Service
public class CustomerService {

    private final ArrayList<Customer> listOfCustomers = new ArrayList<>();

    // Initialize customers for the stored security users
    @PostConstruct //tells Spring to execute a method automatically after creating and initializing the bean
    public void initializeCustomers() {
        Customer customerOne = new Customer("C001", "Alaa");
        Customer customerTwo = new Customer("C002", "Sara");
        listOfCustomers.add(customerOne);
        listOfCustomers.add(customerTwo);
    }

    // Get all customers
    public ArrayList<Customer> getAllCustomers() {
        return listOfCustomers;
    }

    // Get a specific customer by ID
    public Customer getSpecificCustomer(String id) {
        Optional<Customer> firstCustomerResource = listOfCustomers.stream()
                .filter(currCustomer -> id.equals(currCustomer.getId()))
                .findFirst();
        return firstCustomerResource.orElse(null);
    }

    private int nextId =  1;
    // Register a new customer
    public Customer registerCustomer(Customer incomingCustomerObj) {
        String id = "cus-" + nextId;
        incomingCustomerObj.setId(id);
        nextId++;
        listOfCustomers.add(incomingCustomerObj);
        return incomingCustomerObj;
    }

    // Update an existing customer
    public Customer updateExistingCustomer(String id, Customer incomingCustomerObj) {
        Customer existingCustomer = getSpecificCustomer(id);
        if (existingCustomer != null) {
            existingCustomer.setName(incomingCustomerObj.getName());
        }

        return existingCustomer;
    }

    // Delete a specific customer
    public Boolean deleteSpecific(String id) {
        Customer existingCustomer = getSpecificCustomer(id);
        if (existingCustomer == null) {
            return false;
        }
        listOfCustomers.remove(existingCustomer);
        return true;
    }

    // Delete all customers
    public Boolean deleteAll() {
        listOfCustomers.clear();
        return true;
    }

    // Check if customer exists
    public boolean customerExists(String id) {
        return id != null && getSpecificCustomer(id) != null;
    }
}