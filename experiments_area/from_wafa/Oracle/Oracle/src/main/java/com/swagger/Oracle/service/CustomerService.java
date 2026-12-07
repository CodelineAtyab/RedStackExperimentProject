package com.swagger.Oracle.service;

import com.swagger.Oracle.dto.CustomerRequest;
import com.swagger.Oracle.dto.CustomerResponse;
import com.swagger.Oracle.model.Customer;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class CustomerService {

    private final List<Customer> customers = new ArrayList<>();

    private final Map<String, String> customerIds = Map.of(
            "customer1", "C001",
            "customer2", "C002"
    );

    @PostConstruct
    public void initializeCustomers() {

        customers.add(new Customer("C001", "Sara"));
        customers.add(new Customer("C002", "Wafa"));
    }

    public String getCustomerId(String username) {

        return customerIds.get(username);
    }

    public boolean customerExists(String customerId) {

        if (customerId == null) {
            return false;
        }

        Customer foundCustomer = customers.stream()
                .filter(currCustomer -> customerId.equals(currCustomer.getId()))
                .findFirst()
                .orElse(null);

        return foundCustomer != null;
    }

    public List<CustomerResponse> getAllCustomers() {

        List<CustomerResponse> responses = customers.stream()
                .map(customer -> new CustomerResponse(customer.getName())
                        .setCustomerId(customer.getId())
                        .setMessage("Customer exists"))
                .toList();

        return responses;
    }

    public CustomerResponse getCustomer(String id) {

        Customer foundCustomer = customers.stream()
                .filter(currCustomer -> currCustomer.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (foundCustomer != null) {

            CustomerResponse response = new CustomerResponse(foundCustomer.getName())
                    .setCustomerId(foundCustomer.getId())
                    .setMessage("Customer exists");

            return response;
        }

        return null;
    }

    public CustomerResponse addCustomer(CustomerRequest request) {

        Customer customer = new Customer();
        customer.setId(UUID.randomUUID().toString());
        customer.setName(request.name);

        customers.add(customer);

        CustomerResponse response = new CustomerResponse(customer.getName())
                .setCustomerId(customer.getId())
                .setMessage("Created");

        return response;
    }

    public CustomerResponse updateCustomer(String id, CustomerRequest request) {

        Customer foundCustomer = customers.stream()
                .filter(currCustomer -> currCustomer.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (foundCustomer != null) {

            foundCustomer.setName(request.name);

            CustomerResponse response = new CustomerResponse(foundCustomer.getName())
                    .setCustomerId(foundCustomer.getId())
                    .setMessage("Customer updated");

            return response;
        }

        return null;
    }

    public CustomerResponse deleteCustomer(String id) {

        Customer foundCustomer = customers.stream()
                .filter(currCustomer -> currCustomer.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (foundCustomer != null) {

            customers.remove(foundCustomer);

            CustomerResponse response = new CustomerResponse(foundCustomer.getName())
                    .setCustomerId(foundCustomer.getId())
                    .setMessage("Customer deleted");

            return response;
        }

        return null;
    }

    public CustomerResponse deleteAllCustomers() {

        customers.clear();

        CustomerResponse response = new CustomerResponse(null)
                .setMessage("All customers deleted");

        return response;
    }
}