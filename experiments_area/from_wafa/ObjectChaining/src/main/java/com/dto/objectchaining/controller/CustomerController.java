package com.dto.objectchaining.controller;

import com.dto.objectchaining.model.Customer;
import com.dto.objectchaining.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.dto.objectchaining.dto.CustomerRequest;
import com.dto.objectchaining.dto.CustomerResponse;

import java.util.List;

    @RestController
    @RequestMapping("/customers")
    public class CustomerController {
        @Autowired
        private CustomerService customerService;

        @GetMapping
        public ResponseEntity<List<Customer>> getAllCustomers() {
            return customerService.getAllCustomers();
        }

        @GetMapping("/{id}")
        public ResponseEntity<?> getCustomer(@PathVariable String id) {
            return customerService.getCustomer(id);
        }

        @PostMapping
        public ResponseEntity<CustomerResponse> addCustomer(
                @RequestBody CustomerRequest request) {

            return customerService.addCustomer(request);
        }
    }
