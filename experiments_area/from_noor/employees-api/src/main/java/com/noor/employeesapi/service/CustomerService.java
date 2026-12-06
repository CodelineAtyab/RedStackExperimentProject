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
        addCustomer(new Customer("C001", "Customer One", "customer1@example.com"));
        addCustomer(new Customer("C002", "Customer Two", "customer2@example.com"));
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer getCustomerById(String id) {
        return customerRepository.findById(id).orElse(null);
    }

    public boolean addCustomer(Customer newCustomer) {
        if (customerRepository.existsById(newCustomer.getId())) {
            return false;
        }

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
}