package com.employee.api.controllers;

import com.employee.api.models.Customer;
import com.employee.api.models.Feedback;
import com.employee.api.services.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping(path = "/customers")
public class CustomerController {
    ArrayList<Customer> listOfCustomers = new ArrayList<>();
    @Autowired
    private FeedbackService feedbackService;
    @GetMapping
    public ArrayList<Customer> getAllCustomers() {
        return listOfCustomers;
    }

    @GetMapping(path = "/{id}")
    public Customer getSpecificCustomer(@PathVariable String id) {
        return listOfCustomers.stream()
                .filter(currCustomer -> currCustomer.id.equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Customer not found"));
    }

    //GET specific feedback of a customer
    @GetMapping(path = "/{id}/feedback")
    public List<Feedback> getCustomerFeedback(@PathVariable String id) {
        getSpecificCustomer(id);
        return feedbackService.getCustomerFeedback(id);
    }
    @PostMapping
    public Customer registerCustomer(@RequestBody Customer incomingCustomerObj) {
        listOfCustomers.add(incomingCustomerObj);
        return incomingCustomerObj;
    }

    @PutMapping(path = "/{id}")
    public Customer updateCustomer(@PathVariable String id, @RequestBody Customer updatedCustomer) {
        Customer foundCustomer = listOfCustomers.stream()
                .filter(currCustomer -> currCustomer.id.equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found"));

        foundCustomer.name = updatedCustomer.name;
        return foundCustomer;
    }

    @DeleteMapping(path = "/{id}")
    public Customer deleteCustomer(@PathVariable String id) {
        Customer foundCustomer = getSpecificCustomer(id);
        feedbackService.deleteCustomerFeedback(id);
        listOfCustomers.remove(foundCustomer);
        return foundCustomer;
    }

}
