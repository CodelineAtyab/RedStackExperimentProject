
package com.example.DTO.Service;

import com.example.DTO.Customer;
import com.example.DTO.Repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    // Save a customer
    public Customer saveCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    // Get all customers
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    // Get customer by ID
    public Optional<Customer> getCustomerById(String id) {
        return customerRepository.findById(id);
    }

    // Delete customer
    public void deleteCustomer(String id) {
        customerRepository.deleteById(id);
    }

    // Search customers by name
    public List<Customer> searchCustomers(String text) {
        return customerRepository.searchByName(text);
    }

}
