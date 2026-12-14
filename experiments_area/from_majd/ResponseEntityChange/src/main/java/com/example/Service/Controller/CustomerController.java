
package com.example.Service.Controller;

import com.example.Service.Customer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.UUID;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    public ArrayList<Customer> alCustomer = new ArrayList<>();

    @GetMapping("/{id}")
    public ResponseEntity<?> getCustomerById(@PathVariable String id) {

        for (Customer customer : alCustomer) {
            if (customer.id != null && customer.id.equals(id)) {
                return ResponseEntity.ok(customer);
            }
        }


        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer with id "+id+" not found");
    }

    @PostMapping
    public ResponseEntity<?> registerNewCustomer(@RequestBody Customer customer) {

        if (customer.name == null || customer.name.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Customer name is required");
        }

        customer.id = UUID.randomUUID().toString();

        alCustomer.add(customer);

        return ResponseEntity.status(HttpStatus.CREATED).body(customer);
    }

    @GetMapping
    public ResponseEntity<ArrayList<Customer>> getAllCustomers() {
        return ResponseEntity.ok(alCustomer);
    }
}
