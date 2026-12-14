package Security.SpringSecurity.service;

import org.springframework.stereotype.Service;
import Security.SpringSecurity.model.Customer;

import java.util.ArrayList;
import java.util.List;

@Service
public class CustomerService {

    public List<Customer> customers = new ArrayList<>();

    private int nextId = 1;

    public Customer addCustomer(Customer customer) {

        customer.setId(String.valueOf(nextId));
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

    public boolean deleteCustomer(String id) {

        Customer foundCustomer = getCustomer(id);

        if (foundCustomer == null) {
            return false;
        }

        customers.remove(foundCustomer);
        return true;
    }

    public void deleteAllCustomers() {
        customers.clear();
    }
}


