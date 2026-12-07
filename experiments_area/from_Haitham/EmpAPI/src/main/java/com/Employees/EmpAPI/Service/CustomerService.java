package com.Employees.EmpAPI.Service;

import com.Employees.EmpAPI.Models.Customer;
import com.Employees.EmpAPI.Models.Feedback;
import com.Employees.EmpAPI.repository.CustomerRepository;
import com.Employees.EmpAPI.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class CustomerService {
    private final CustomerRepository customers;
    private final FeedbackRepository feedback;
    private final Map<String, String> profileKeysByUsername;

    @Autowired
    public CustomerService(CustomerRepository customers, FeedbackRepository feedback,
            @Qualifier("profileKeysByUsername") Map<String, String> profileKeysByUsername) {
        this.customers = customers;
        this.feedback = feedback;
        this.profileKeysByUsername = profileKeysByUsername;
    }

    public List<Customer> findAll() {
        return customers.findAll();
    }

    public Customer findById(String id) {
        return customers.findById(id).orElse(null);
    }

    public Customer create(String name, String requestedProfileKey) {
        String profileKey = requestedProfileKey != null && profileKeysByUsername.containsValue(requestedProfileKey)
                ? requestedProfileKey : null;
        try {
            return customers.save(new Customer(null, name, profileKey));
        } catch (DataIntegrityViolationException exception) {
            if (profileKey != null && customers.existsByProfileKey(profileKey)) {
                return null;
            }
            throw exception;
        }
    }

    public Customer update(String id, String name) {
        Customer customer = findById(id);
        if (customer == null) {
            return null;
        }
        customer.name = name;
        return customers.save(customer);
    }

    public boolean delete(String id) {
        Customer customer = findById(id);
        if (customer == null) {
            return false;
        }
        customers.delete(customer);
        return true;
    }

    public List<Feedback> findFeedback(String id) {
        if (!customers.existsById(id)) {
            return null;
        }
        return feedback.findAllByCustomer_Id(id);
    }

    public String findProfileKey(String username) {
        return profileKeysByUsername.get(username);
    }

    public Customer findByProfileKey(String profileKey) {
        return customers.findByProfileKey(profileKey).orElse(null);
    }
    public List<Customer> searchByName(String name){
        return customers.searchByName(name);
    }
}
