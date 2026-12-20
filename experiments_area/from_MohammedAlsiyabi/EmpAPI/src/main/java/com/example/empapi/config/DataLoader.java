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
        Customer sara = new Customer("Sara");
        sara.setId("C001");
        sara.setCode("C001");
        customerService.create(sara);

        Customer noor = new Customer("Noor");
        noor.setId("C002");
        noor.setCode("C002");
        customerService.create(noor);
    }
}
