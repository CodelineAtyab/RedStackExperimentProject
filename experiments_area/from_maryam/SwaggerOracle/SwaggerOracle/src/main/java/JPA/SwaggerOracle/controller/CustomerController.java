
package JPA.SwaggerOracle.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;

import JPA.SwaggerOracle.model.Customer;
import JPA.SwaggerOracle.service.CustomerService;
import JPA.SwaggerOracle.dto.CustomerRequest;
import JPA.SwaggerOracle.dto.CustomerResponse;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/customers")
@PreAuthorize("hasRole('ADMIN')")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @PostMapping
    public ResponseEntity<?> addCustomer(@RequestBody CustomerRequest request) {

        if (request == null || request.getName() == null
                || request.getName().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Customer name is required");
        }

        Customer customer = new Customer(request.getName());
        Customer savedCustomer = customerService.addCustomer(customer);

        CustomerResponse response = new CustomerResponse(
                savedCustomer.getId(),
                savedCustomer.getName()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {

        List<CustomerResponse> responseList = new ArrayList<>();

        for (Customer customer : customerService.getAllCustomers()) {
            CustomerResponse response = new CustomerResponse(
                    customer.getId(),
                    customer.getName()
            );

            responseList.add(response);
        }

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCustomer(@PathVariable String id) {

        Customer customer = customerService.getCustomer(id);

        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer " + id + " not found");
        }

        CustomerResponse response = new CustomerResponse(
                customer.getId(),
                customer.getName()
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> updateCustomer(
            @PathVariable String id,
            @RequestBody CustomerRequest request) {

        Customer customer = customerService.getCustomer(id);

        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer " + id + " not found");
        }

        if (request == null || request.getName() == null
                || request.getName().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Customer name is required");
        }

        customer.setName(request.getName());

        CustomerResponse response = new CustomerResponse(
                customer.getId(),
                customer.getName()
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCustomer(@PathVariable String id) {

        boolean deleted = customerService.deleteCustomer(id);

        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer " + id + " not found");
        }

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body("Customer " + id + " deleted");
    }

    @DeleteMapping
    public ResponseEntity<?> deleteAllCustomers() {

        customerService.deleteAllCustomers();

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body("All customers deleted");
    }
}
