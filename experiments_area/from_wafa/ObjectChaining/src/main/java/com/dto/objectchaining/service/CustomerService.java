package com.dto.objectchaining.service;

import com.dto.objectchaining.model.Customer;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.dto.objectchaining.dto.CustomerResponse;
import com.dto.objectchaining.dto.CustomerRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class CustomerService {

    private List<Customer> customers = new ArrayList<>();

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

    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {

        List<CustomerResponse> responses = customers.stream()
                .map(customer -> new CustomerResponse(customer.getName())
                        .setCustomerId(customer.getId())
                        .setMessage("Customers exists"))
                .toList();

        return ResponseEntity.status(200).body(responses);
    }

    public ResponseEntity<CustomerResponse> getCustomer(String id) {

        Customer foundCustomer = customers.stream()
                .filter(currCustomer -> currCustomer.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (foundCustomer != null) {

            CustomerResponse response = new CustomerResponse(foundCustomer.getName())
                    .setCustomerId(foundCustomer.getId())
                    .setMessage("Customer exists");

            return ResponseEntity.status(200).body(response);
        }

        CustomerResponse response = new CustomerResponse(null)
                .setCustomerId(id)
                .setMessage("Customer " + id + " not found");

        return ResponseEntity.status(404).body(response);
    }

    public ResponseEntity<CustomerResponse> addCustomer(CustomerRequest request) {

        Customer customer = new Customer();

        customer.setId(UUID.randomUUID().toString());
        customer.setName(request.name);

        customers.add(customer);

        CustomerResponse response = new CustomerResponse(customer.getName())
                .setCustomerId(customer.getId())
                .setMessage("Created");

        return ResponseEntity.status(201).body(response);
    }
}