
package com.noor.employeesapi.controller;

import com.noor.employeesapi.dto.CustomerRequest;
import com.noor.employeesapi.dto.CustomerResponse;
import com.noor.employeesapi.model.Customer;
import com.noor.employeesapi.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse()
                .setId(customer.getId())
                .setName(customer.getName())
                .setEmail(customer.getEmail());
    }

    @GetMapping
    public List<CustomerResponse> getAllCustomers() {
        return customerService.getAllCustomers()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(
            @PathVariable String id) {

        Customer customer = customerService.getCustomerById(id);

        if (customer == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(toResponse(customer));
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> addCustomer(
            @RequestBody CustomerRequest request) {

        Customer customer = new Customer(
                UUID.randomUUID().toString(),
                request.getName(),
                request.getEmail()
        );

        if (customerService.addCustomer(customer)) {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(toResponse(customer));
        }

        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable String id,
            @RequestBody CustomerRequest request) {

        Customer updatedCustomer = new Customer(
                id,
                request.getName(),
                request.getEmail()
        );

        Customer customer = customerService.updateCustomer(
                id, updatedCustomer
        );

        if (customer == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(toResponse(customer));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable String id) {

        if (customerService.deleteCustomer(id)) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }
}
