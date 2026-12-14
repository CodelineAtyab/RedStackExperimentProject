package com.reddesk.desk_api.service;

import com.reddesk.desk_api.model.Customer;
import com.reddesk.desk_api.repository.CustomerRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Optional;

@Service
public class CustomerService {
    @Autowired
    private CustomerRepository customerRepository;

    @PostConstruct
    public void generateDummyCustomers() {
        if (customerRepository.count() == 0) {
            customerRepository.save(new Customer("Abdullah"));
            customerRepository.save(new Customer("AlAyhem"));
            customerRepository.save(new Customer("Buthaina"));
        }
    }

    public ArrayList<Customer> getAllCustomers() { return (ArrayList<Customer>) customerRepository.findAll(); }

    public Customer getSpecificCustomer(String id) { return customerRepository.findById(id).orElse(new Customer()); }

    public Customer registerCustomer(Customer incomingCustomerObj) { return customerRepository.save(incomingCustomerObj); }

    public Customer updateExistingCustomer(String id, Customer incomingCustomerObj) {
        Customer existingCustomer = getSpecificCustomer(id);
        existingCustomer.name = incomingCustomerObj.name;
        return customerRepository.save(existingCustomer);
    }

    public Boolean deleteSpecific(String id) {
        customerRepository.deleteById(id);
        return true;
    }

    public Boolean deleteAll() {
        customerRepository.deleteAll();
        return true;
    }
}
