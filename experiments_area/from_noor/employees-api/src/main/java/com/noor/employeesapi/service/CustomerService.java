package com.noor.employeesapi.service;

import com.noor.employeesapi.model.Customer;
import com.noor.employeesapi.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;

import java.util.List;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @PostConstruct
    public void initializeCustomers() {
        if (!customerRepository.existsByEmail("customer1@example.com")) {
            addCustomer(new Customer("Customer One", "customer1@example.com"));
        }

        if (!customerRepository.existsByEmail("customer2@example.com")) {
            addCustomer(new Customer("Customer Two", "customer2@example.com"));
        }
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer getCustomerById(String id) {
        return customerRepository.findById(id).orElse(null);
    }

    public Customer getCustomerByEmail(String email) {
        return customerRepository.findByEmail(email);
    }

    public boolean addCustomer(Customer newCustomer) {
        newCustomer.setId(null);
        customerRepository.save(newCustomer);
        return true;
    }

    public Customer updateCustomer(String id, Customer updatedCustomer) {
        Customer customer = getCustomerById(id);

        if (customer == null) {
            return null;
        }

        customer.setName(updatedCustomer.getName());
        customer.setEmail(updatedCustomer.getEmail());

        return customerRepository.save(customer);
    }

    public boolean deleteCustomer(String id) {
        if (customerRepository.existsById(id)) {
            customerRepository.deleteById(id);
            return true;
        }

        return false;
    }

    public List<Customer> searchCustomersByName(String text) {
        return customerRepository.searchByName(text);
    }
}