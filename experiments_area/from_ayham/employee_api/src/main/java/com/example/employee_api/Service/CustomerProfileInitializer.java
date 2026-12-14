package com.example.employee_api.Service;

import java.util.Map;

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
        for (String customerId : customerIdsByUsername.values()) {
            if (!customerService.exists(customerId)) {
                Customer customer = new Customer();
                customer.id = customerId;
                customerService.create(customer);
            }
        }
    }
}
