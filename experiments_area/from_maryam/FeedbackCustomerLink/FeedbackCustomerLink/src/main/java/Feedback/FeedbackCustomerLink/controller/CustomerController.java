
package Feedback.FeedbackCustomerLink.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import Feedback.FeedbackCustomerLink.model.Customer;
import Feedback.FeedbackCustomerLink.service.CustomerService;

import java.util.List;

@RestController
@RequestMapping("/customers")
public class  CustomerController {

    @Autowired
    private CustomerService customerService;

    @PostMapping
    public Customer addCustomer(@RequestBody Customer customer) {
        return customerService.addCustomer(customer);
    }

    @GetMapping
    public List<Customer> getAllCustomers() {

        return customerService.getAllCustomers();
    }

    @GetMapping("/{id}")
    public Customer getCustomer(@PathVariable String id) {

        return customerService.getCustomer(id);
    }
}
