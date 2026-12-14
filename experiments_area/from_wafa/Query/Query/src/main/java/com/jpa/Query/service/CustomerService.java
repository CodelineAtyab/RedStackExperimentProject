package com.jpa.Query.service;

import com.jpa.Query.dto.CustomerRequest;
import com.jpa.Query.dto.CustomerResponse;
import com.jpa.Query.model.Customer;
import com.jpa.Query.repository.CustomerRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    private final Map<String, String> customerIds = new HashMap<>();

    @PostConstruct
    public void initializeCustomers() {

        if (customerRepository.count() == 0) {

            customerRepository.save(new Customer("Sara"));
            customerRepository.save(new Customer("Wafa"));
        }

        for (Customer customer : customerRepository.findAll()) {

            if ("Sara".equals(customer.getName())) {

                customerIds.put("customer1", customer.getId());
            }

            if ("Wafa".equals(customer.getName())) {

                customerIds.put("customer2", customer.getId());
            }
        }
    }

    public String getCustomerId(String username) {

        return customerIds.get(username);
    }

    public boolean customerExists(String customerId) {

        if (customerId == null) {
            return false;
        }

        Customer foundCustomer = customerRepository.findById(customerId)
                .orElse(null);

        return foundCustomer != null;
    }

    public List<CustomerResponse> getAllCustomers() {

        List<CustomerResponse> responses = customerRepository.findAll().stream()
                .map(customer -> new CustomerResponse(customer.getName())
                        .setCustomerId(customer.getId())
                        .setMessage("Customer exists"))
                .toList();

        return responses;
    }

    public List<CustomerResponse> searchCustomers(String text) {

        List<CustomerResponse> responses = customerRepository.searchCustomers(text).stream()
                .map(customer -> new CustomerResponse(customer.getName())
                        .setCustomerId(customer.getId())
                        .setMessage("Customer exists"))
                .toList();

        return responses;
    }

    public CustomerResponse getCustomer(String id) {

        Customer foundCustomer = customerRepository.findById(id)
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
        customer.setName(request.name);

        customerRepository.save(customer);

        CustomerResponse response = new CustomerResponse(customer.getName())
                .setCustomerId(customer.getId())
                .setMessage("Created");

        return response;
    }

    public CustomerResponse updateCustomer(String id, CustomerRequest request) {

        Customer foundCustomer = customerRepository.findById(id)
                .orElse(null);

        if (foundCustomer != null) {

            foundCustomer.setName(request.name);

            customerRepository.save(foundCustomer);

            CustomerResponse response = new CustomerResponse(foundCustomer.getName())
                    .setCustomerId(foundCustomer.getId())
                    .setMessage("Customer updated");

            return response;
        }

        return null;
    }

    public CustomerResponse deleteCustomer(String id) {

        Customer foundCustomer = customerRepository.findById(id)
                .orElse(null);

        if (foundCustomer != null) {

            customerRepository.deleteById(id);

            CustomerResponse response = new CustomerResponse(foundCustomer.getName())
                    .setCustomerId(foundCustomer.getId())
                    .setMessage("Customer deleted");

            return response;
        }

        return null;
    }

    public CustomerResponse deleteAllCustomers() {

        customerRepository.deleteAll();

        CustomerResponse response = new CustomerResponse(null)
                .setMessage("All customers deleted");

        return response;
    }
}