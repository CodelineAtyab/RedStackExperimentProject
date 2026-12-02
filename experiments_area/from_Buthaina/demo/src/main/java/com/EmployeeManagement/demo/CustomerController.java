package com.EmployeeManagement.demo;
import com.EmployeeManagement.demo.dto.CustomerRequest;
import com.EmployeeManagement.demo.dto.CustomerResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.EmployeeManagement.demo.Customer;
import java.util.List;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private List<Customer> customers = DataStore.customers;

    // 1. POST - Add customer
    // 1. POST - Add customer
    @PostMapping
    public ResponseEntity<CustomerResponse> addCustomer(
            @RequestBody CustomerRequest request) {

        String id = String.valueOf(customers.size() + 1);

        Customer customer = new Customer(id, request.getName());

        customers.add(customer);

        CustomerResponse response =
                new CustomerResponse(
                        customer.getId(),
                        customer.getName(),
                        "Created"
                ).setMessage("Customer created successfully");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 2. GET - Get all customers
    @GetMapping
    public List<Customer> getAllCustomers() {

        return customers;
    }

    // 3. GET - Get one customer
    @GetMapping("/{id}")
    public ResponseEntity<?> getCustomer(@PathVariable String id) {

        Customer customer = customers.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer not found");
        }

        return ResponseEntity.ok(customer);
    }

    // 4. PUT - Update customer
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCustomer(
            @PathVariable String id,
            @RequestBody Customer updatedCustomer) {

        for (int i = 0; i < customers.size(); i++) {

            if (customers.get(i).getId().equals(id)) {

                updatedCustomer.setId(id);

                customers.set(i, updatedCustomer);

                return ResponseEntity.ok(updatedCustomer);
            }
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Customer not found");
    }

    // 5. DELETE - Delete customer
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCustomer(@PathVariable String id) {

        boolean removed = customers.removeIf(
                customer -> customer.getId().equals(id)
        );

        if (!removed) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer not found");
        }

        return ResponseEntity.ok("Customer deleted successfully");
    }
}
