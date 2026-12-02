package com.reddesk.desk_api.service;

import com.reddesk.desk_api.model.Customer;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Optional;

@Service
public class CustomerService {
    private ArrayList<Customer> listOfCustomers = new ArrayList<>();

    @PostConstruct
    public void generateDummyCustomers() {
        listOfCustomers.add(new Customer("89783ec5-7ed6-4d5c-88b1-115c02f4629a", "Abdullah"));
        listOfCustomers.add(new Customer("cb42d0bc-ab38-464e-8aca-d0c195acb5fb", "AlAyhem"));
        listOfCustomers.add(new Customer("913adc10-6cf5-4981-a129-fe092ab7b778", "Noor"));
    }

    public ArrayList<Customer> getAllCustomers() {
        return listOfCustomers;
    }

    public Customer getSpecificCustomer(String id) {
        Optional<Customer> firstCustomerResource = listOfCustomers.stream().filter((currCustomer) -> {
            return currCustomer.id.equals(id);
        }).findFirst();

        return firstCustomerResource.orElse(new Customer());
    }

    public Customer registerCustomer(Customer incomingCustomerObj) {
        listOfCustomers.add(incomingCustomerObj);
        return incomingCustomerObj;
    }

    public Customer updateExistingCustomer(String id, Customer incomingCustomerObj) {
        Customer existingCustomer = null;
        Optional<Customer> firstCustomerResource = listOfCustomers.stream().filter((currCustomer) -> {
            return currCustomer.id.equals(id);
        }).findFirst();

        if (firstCustomerResource.isPresent()) {
            existingCustomer = firstCustomerResource.get();
            existingCustomer.name = incomingCustomerObj.name;
        }

        return existingCustomer;
    }

    public Boolean deleteSpecific(String id) {
        Optional<Customer> firstCustomerResource = listOfCustomers.stream().filter((currCustomer) -> {
            return currCustomer.id.equals(id);
        }).findFirst();

        listOfCustomers.remove(firstCustomerResource.get());
        return true;
    }

    public Boolean deleteAll() {
        listOfCustomers = new ArrayList<>();
        return true;
    }
}
