package com.reddesk.desk_api.controller;

import com.reddesk.desk_api.dto.CustomerResponse;
import com.reddesk.desk_api.model.Customer;
import com.reddesk.desk_api.service.CustomerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping(path = "/customers")
@PreAuthorize("hasRole('ADMIN')")
public class CustomerController {
    private static final Logger log = LoggerFactory.getLogger(CustomerController.class);

    @Autowired
    CustomerService customerService;

    @GetMapping
    public ArrayList<Customer> getAllCustomers() {
        log.info("GET /customers - fetching all customers");
        ArrayList<Customer> customers = customerService.getAllCustomers();
        log.info("GET /customers - returned {} customers", customers.size());
        return customers;
    }

    @GetMapping(path = "/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public ResponseEntity<CustomerResponse> getSpecificCustomer(@PathVariable String id) {
        log.info("GET /customers/{} - fetching customer", id);
        Customer fetchedCustomer = customerService.getSpecificCustomer(id);
        if (fetchedCustomer.id == null && fetchedCustomer.name == null) {
            log.warn("GET /customers/{} - customer not found", id);
            CustomerResponse response = new CustomerResponse("Customer not found", "INFO").setCustomerId("0", "Anonymous");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        CustomerResponse response = new CustomerResponse("Customer Exists!", "INFO").setCustomerId(fetchedCustomer.id, fetchedCustomer.name);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping
    public ResponseEntity<Customer> registerCustomer(@RequestBody Customer incomingCustomerObj) {
        log.info("POST /customers - registering customer with name '{}'", incomingCustomerObj.name);
        Customer registeredCustomer = customerService.registerCustomer(incomingCustomerObj);
        log.info("POST /customers - customer registered with id {}", registeredCustomer.id);
        return ResponseEntity.status(HttpStatus.CREATED).body(registeredCustomer);
    }

    @PatchMapping(path = "/{id}")
    public Customer updateExistingCustomer(@PathVariable String id, @RequestBody Customer incomingCustomerObj) {
        log.info("PATCH /customers/{} - updating customer", id);
        return customerService.updateExistingCustomer(id, incomingCustomerObj);
    }

    @DeleteMapping(path = "/{id}")
    public Boolean deleteSpecific(@PathVariable String id) {
        log.info("DELETE /customers/{} - deleting customer", id);
        Boolean deleted = customerService.deleteSpecific(id);
        if (!Boolean.TRUE.equals(deleted)) {
            log.warn("DELETE /customers/{} - nothing was deleted", id);
        }
        return deleted;
    }

    @DeleteMapping
    public Boolean deleteAll() {
        log.warn("DELETE /customers - deleting ALL customers");
        return customerService.deleteAll();
    }
}
