package Object.ObjectChaining.service;

import org.springframework.stereotype.Service;
import Object.ObjectChaining.model.Customer;

import java.util.ArrayList;
import java.util.List;

@Service
public class CustomerService {


    public List<Customer> customers = new ArrayList<>();

    //we need  id because the server to automatically generate an id for each customer instead of having the client send it from Postman.
    private int nextId = 1;

    public Customer addCustomer(Customer customer) {

        //assigns an id to the customer and converts the integer value into a String
        customer.setId(String.valueOf(nextId));
        //increases nextId by 1, so the next customer gets a new ID
        nextId++;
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








