package com.Employees.EmpAPI.Service;

import com.Employees.EmpAPI.Models.Customer;
import com.Employees.EmpAPI.Models.Feedback;
import com.Employees.EmpAPI.enums.FeedbackType;
import com.Employees.EmpAPI.repository.CustomerRepository;
import com.Employees.EmpAPI.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FeedbackService {
    private final FeedbackRepository feedback;
    private final CustomerRepository customers;

    @Autowired
    public FeedbackService(FeedbackRepository feedback, CustomerRepository customers) {
        this.feedback = feedback;
        this.customers = customers;
    }

    public List<Feedback> findAll() {
        return feedback.findAll();
    }

    public Feedback findById(String id) {
        return feedback.findById(id).orElse(null);
    }

    public Feedback create(String message, String customerId, FeedbackType type) {
        Customer customer = customers.findById(customerId).orElse(null);
        if (customer == null) {
            return null;
        }
        return feedback.save(new Feedback(null, message, customer, type));
    }

    public Feedback update(String id, String message, FeedbackType type) {
        Feedback entry = findById(id);
        if (entry == null) {
            return null;
        }
        entry.update(message, type);
        return feedback.save(entry);
    }

    public boolean delete(String id) {
        Feedback entry = findById(id);
        if (entry == null) {
            return false;
        }
        feedback.delete(entry);
        return true;
    }

    public void deleteAll() {
        feedback.deleteAllInBatch();
    }
    public List<Feedback>FindByType(FeedbackType type){
        return feedback.findByType(type);
    }
    public List<Feedback> feedbackbycustomernamee(String name){
        return feedback.feedbackbycustomername(name);
    }
}
