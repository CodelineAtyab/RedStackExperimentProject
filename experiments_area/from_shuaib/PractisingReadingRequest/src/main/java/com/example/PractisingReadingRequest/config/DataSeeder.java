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
        customerService.createWithId("C001", "Customer One");
        customerService.createWithId("C002", "Customer Two");
    }
}