package Feedback.FeedbackCustomerLink.service;

import org.springframework.stereotype.Service;
import Feedback.FeedbackCustomerLink.model.Customer;

import java.util.ArrayList;
import java.util.List;

@Service
public class CustomerService {


    public List<Customer> customers = new ArrayList<>();

    public Customer addCustomer(Customer customer) {
        customers.add(customer);
        return customer;
    }

    public List<Customer> getAllCustomers() {
        return customers;
    }

    public Customer getCustomer(String id) {

        Customer foundCustomer = customers.stream().filter((currCustomer) -> {
            return currCustomer.getId().equals(id);
        }).findFirst().orElse(null);

        return foundCustomer;
    }
}








