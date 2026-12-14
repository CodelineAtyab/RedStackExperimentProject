
package Advanced.JPAOOPSQL.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import Advanced.JPAOOPSQL.model.Customer;
import Advanced.JPAOOPSQL.service.CustomerService;
import Advanced.JPAOOPSQL.dto.CustomerRequest;
import Advanced.JPAOOPSQL.dto.CustomerResponse;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/customers")
@PreAuthorize("hasRole('ADMIN')")
public class CustomerController {

    private static final Logger logger = LoggerFactory.getLogger(CustomerController.class);

    @Autowired
    private CustomerService customerService;

    @PostMapping
    public ResponseEntity<?> addCustomer(@RequestBody CustomerRequest request) {

        if (request == null || request.getName() == null
                || request.getName().isBlank()) {
            logger.warn("Cannot add customer because the name is missing");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Customer name is required");
        }

        Customer customer = new Customer(request.getName());
        Customer savedCustomer = customerService.addCustomer(customer);

        logger.info("Customer added successfully with ID: {}", savedCustomer.getId());

        CustomerResponse response = new CustomerResponse(
                savedCustomer.getId(),
                savedCustomer.getName()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {

        logger.info("Getting all customers");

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
            logger.warn("Customer not found with ID: {}", id);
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
            logger.warn("Cannot update customer. ID not found: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer " + id + " not found");
        }

        if (request == null || request.getName() == null
                || request.getName().isBlank()) {
            logger.warn("Cannot update customer because the name is missing");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Customer name is required");
        }

        customer.setName(request.getName());

        CustomerResponse response = new CustomerResponse(
                customer.getId(),
                customer.getName()
        );

        logger.info("Customer updated successfully with ID: {}", id);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCustomer(@PathVariable String id) {

        boolean deleted = customerService.deleteCustomer(id);

        if (!deleted) {
            logger.warn("Cannot delete customer. ID not found: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer " + id + " not found");
        }

        logger.info("Customer deleted successfully with ID: {}", id);

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body("Customer " + id + " deleted");
    }

    @DeleteMapping
    public ResponseEntity<?> deleteAllCustomers() {

        customerService.deleteAllCustomers();

        logger.info("All customers deleted");

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body("All customers deleted");
    }

    // use it to can search customer when need to do this GET /customers/search?text=Sal
    @GetMapping("/search")
    public ResponseEntity<List<CustomerResponse>> searchCustomers(
            @RequestParam String text) {

        logger.info("Searching customers with name text: {}", text);

        List<CustomerResponse> responseList = new ArrayList<>();

        for (Customer customer : customerService.searchCustomersByName(text)) {
            CustomerResponse response = new CustomerResponse(
                    customer.getId(),
                    customer.getName()
            );

            responseList.add(response);
        }

        return ResponseEntity.status(HttpStatus.OK).body(responseList);
    }
}
