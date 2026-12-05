package com.example.empapi.service;

import com.example.empapi.model.Customer;
import com.example.empapi.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    public Customer create(Customer customer) {
        return customerRepository.save(customer);
    }

    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    public Customer findById(String id) {
        return customerRepository.findById(id).orElse(null);
    }

    public Customer findByCode(String code) {
        return customerRepository.findByCode(code);
    }

    public Customer update(String id, String name) {
        Customer customer = customerRepository.findById(id).orElse(null);
        if (customer != null) {
            customer.setName(name);
            customerRepository.save(customer);
        }
        return customer;
    }

    public boolean delete(String id) {
        if (!customerRepository.existsById(id)) {
            return false;
        }
        customerRepository.deleteById(id);
        return true;
    }

    public void deleteAll() {
        customerRepository.deleteAll();
    }
}