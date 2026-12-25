package com.example.RestControllers;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Optional;

@Service
public class CustomerService {
    private ArrayList<Customer> listOfCustomers = new ArrayList<>();

    public ArrayList<Customer> getAll() {
        return listOfCustomers;
    }

    public Optional<Customer> getById(String id) {
        for(Customer customerData: listOfCustomers){
            if(customerData.id.equals(id))
                return Optional.of(customerData);

        }

        return Optional.empty();
    }

    public boolean exists(String id) {

        for(Customer customer:listOfCustomers){
            if(customer.id.equals(id))
                return true;
        }
        return false;
    }

    public Customer add(Customer customer) {
        listOfCustomers.add(customer);
        return customer;
    }

    public Optional<Customer> update(String id, Customer updated) {
      for(Customer customer:listOfCustomers){
          if(customer.id.equals(id)) {
              customer.name = updated.name;
          return Optional.of(customer);
          }



      }

        return Optional.empty();


    }

    public boolean delete(String id) {
        for(Customer customer: listOfCustomers){
            if(customer.id.equals(id)) {
                listOfCustomers.remove(customer);
                return true;
            }
        }

        return false;
    }
}