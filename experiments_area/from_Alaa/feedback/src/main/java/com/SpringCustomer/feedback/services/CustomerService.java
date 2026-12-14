package com.SpringCustomer.feedback.services;

import com.SpringCustomer.feedback.models.Customer;
import com.SpringCustomer.feedback.repository.CustomerRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private UserAccountService userAccountService;

    // Initialize dummy customers
    @PostConstruct
    public void initializeCustomers() {
        if (customerRepository.count() == 0) {

            Customer customerOne = new Customer();
            customerOne.setName("Alaa");


            Customer customerTwo = new Customer();
            customerTwo.setName("Sara");

            customerRepository.save(customerOne);
            customerRepository.save(customerTwo);

            userAccountService.setUser("customer1", customerOne.getId());
            userAccountService.setUser("customer2", customerTwo.getId());

        }
    }

    // Get all customers
    public List<Customer> getAllCustomers() {return customerRepository.findAll();}

    // Search customers by name
    public List<Customer> getCustomerSpecificName(String name) {
        return customerRepository.findByNameContainingIgnoreCase(name);
    }

    // Get a specific customer by ID
    public Customer getSpecificCustomer(String id) {
        return customerRepository.findById(id).orElse(null);
    }

    // Register a new customer
    public Customer registerCustomer(Customer incomingCustomerObj) {
        return customerRepository.save(incomingCustomerObj);
    }

    // Update an existing customer
    public Customer updateExistingCustomer(String id, Customer incomingCustomerObj) {
        Customer existingCustomer = getSpecificCustomer(id);
        existingCustomer.setName(incomingCustomerObj.getName());
        return customerRepository.save(existingCustomer);
    }

    // Delete a specific customer

    public Boolean deleteSpecific(String id) {
        customerRepository.deleteById(id);
        return true;
    }

    // Delete all customers
    public Boolean deleteAll() {
        customerRepository.deleteAll();
        return true;
    }

    // Check if customer exists
    public boolean customerExists(String id) {
        return id != null && customerRepository.existsById(id);
    }
}