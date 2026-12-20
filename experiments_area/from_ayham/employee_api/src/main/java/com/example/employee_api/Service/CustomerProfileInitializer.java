package com.example.employee_api.Service;

import java.util.Map;
import java.util.Optional;

import com.example.employee_api.Model.Customer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class CustomerProfileInitializer implements ApplicationRunner {
    private final CustomerService customerService;
    private final Map<String, String> customerIdsByUsername;

    public CustomerProfileInitializer(
            CustomerService customerService,
            @Qualifier("customerIdsByUsername") Map<String, String> customerIdsByUsername) {
        this.customerService = customerService;
        this.customerIdsByUsername = customerIdsByUsername;
    }

    @Override
    public void run(ApplicationArguments args) {
        customerIdsByUsername.clear();
        for (String username : new String[] {"customer1", "customer2"}) {
            Optional<Customer> existingCustomer = customerService.findByProfileUsername(username);
            Customer customer;
            if (existingCustomer.isPresent()) {
                customer = existingCustomer.get();
            } else {
                customer = new Customer();
                customer.profileUsername = username;
                customer = customerService.create(customer);
            }
            customerIdsByUsername.put(username, customer.id);
        }
    }
}
