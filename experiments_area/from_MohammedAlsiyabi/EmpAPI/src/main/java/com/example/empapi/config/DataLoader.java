package com.example.empapi.config;

import com.example.empapi.model.Customer;
import com.example.empapi.service.CustomerService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final CustomerService customerService;

    public DataLoader(CustomerService customerService) {
        this.customerService = customerService;
    }

    @Override
    public void run(String... args) {
        if (customerService.findByCode("C001") == null) {
            Customer sara = new Customer("Sara");
            sara.setCode("C001");
            customerService.create(sara);
        }
        if (customerService.findByCode("C002") == null) {
            Customer noor = new Customer("Noor");
            noor.setCode("C002");
            customerService.create(noor);
        }
    }
}