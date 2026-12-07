package com.example.PractisingReadingRequest.config;

import com.example.PractisingReadingRequest.service.CustomerService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final CustomerService customerService;

    public DataSeeder(CustomerService customerService) {
        this.customerService = customerService;
    }

    @Override
    public void run(String... args) {
        if (customerService.findByUsername("customer1") == null) {
            customerService.createWithUsername("Customer One", "customer1");
        }
        if (customerService.findByUsername("customer2") == null) {
            customerService.createWithUsername("Customer Two", "customer2");
        }
    }
}