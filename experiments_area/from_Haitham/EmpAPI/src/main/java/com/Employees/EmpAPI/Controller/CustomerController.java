package com.Employees.EmpAPI.Controller;


import com.Employees.EmpAPI.DTO.CustomerRequest;
import com.Employees.EmpAPI.DTO.CustomerResponse;
import com.Employees.EmpAPI.Models.Customer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Map;

@RestController
@RequestMapping(path = "/customers")
@PreAuthorize("hasRole('ADMIN')")
public class CustomerController {
    private final Map<String, String> customerIdsByUsername;

    public CustomerController(
            @Qualifier("customerIdsByUsername") Map<String, String> customerIdsByUsername) {
        this.customerIdsByUsername = customerIdsByUsername;
    }
    public static ArrayList<Customer> listOfCustomers = new ArrayList<>();
    @GetMapping
    public ResponseEntity<ArrayList<Customer>> getAllCustomers() {

        return ResponseEntity.ok(listOfCustomers);
    }

    @GetMapping(path = "/{id}")
    public ResponseEntity<CustomerResponse> getSpecific(@PathVariable String id){

        for (int i = 0; i < listOfCustomers.size(); i++) {
            Customer cust = listOfCustomers.get(i);
            if(cust.id.equals(id)){
                CustomerResponse response =new CustomerResponse(cust.id, cust.name, "").setMsg("Customer found");
                return ResponseEntity.ok(response);
            }
        }CustomerResponse response = new CustomerResponse(id,null,"").setMsg("Customer not found");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @PostMapping
    public ResponseEntity<?> registerCustomer(@RequestBody CustomerRequest incomingCustomerObj) {
        if((incomingCustomerObj.id == null || incomingCustomerObj.id.isBlank()) || (incomingCustomerObj.name == null || incomingCustomerObj.name.isBlank())){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Customer ID and name are required and cannot be blank.");
        }
        Customer cust = new Customer(incomingCustomerObj.id,incomingCustomerObj.name);
        listOfCustomers.add(cust);
        CustomerResponse response = new CustomerResponse(incomingCustomerObj.id,incomingCustomerObj.name,"").setMsg("Customer Created Successfully.");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping(path = "/{id}")
    public ResponseEntity<?> update(@PathVariable String id, @RequestBody Customer incomingCustomerObj){
        if((incomingCustomerObj.name == null || incomingCustomerObj.name.isBlank())){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Customer name is required and cannot be blank.");
        }
        for (int i = 0; i < listOfCustomers.size(); i++) {
            if(listOfCustomers.get(i).id().equals(id)){
                Customer xx = new Customer((String) listOfCustomers.get(i).id(), incomingCustomerObj.name);
                listOfCustomers.set(i,xx);
                return ResponseEntity.ok(xx);
            }
        }return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body("Cannot update. Customer with ID " + id + " not found.");
    }
    @DeleteMapping(path = "/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        for (int i = 0; i < listOfCustomers.size(); i++) {
            if(listOfCustomers.get(i).id().equals(id)){
                for (int j = FeedbackController.listOfFeedback.size()-1; j >= 0; j--) {
                    if(FeedbackController.listOfFeedback.get(j).customerId().equals(id)){
                    FeedbackController.listOfFeedback.remove(j);
                    }

                }
                listOfCustomers.remove(i);
                return ResponseEntity.status(HttpStatus.ACCEPTED).body("Customer and associated feedback deleted successfully");
            }
        }

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body("Cannot delete. Customer with ID " + id + " not found.");
    }

    @GetMapping(path = "/{id}/feedback")
    public ResponseEntity<?> getallfeedback(@PathVariable String id) {
        for (int i = 0; i < listOfCustomers.size(); i++) {
            if (listOfCustomers.get(i).id().equals(id)) {
                ArrayList<FeedbackController.Feedback> customerFeedback = new ArrayList<>();
                for (FeedbackController.Feedback xx : FeedbackController.listOfFeedback) {
                    if (xx.customerId().equals(id)) {
                        customerFeedback.add(xx);
                    }
                }
                return ResponseEntity.ok(customerFeedback);
            }
        }
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body("Customer with ID " + id + " not found.");
    }

    @GetMapping("/profile")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> getProfile(Authentication authentication) {
        String customerId = customerIdsByUsername.get(authentication.getName());

        if (customerId == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("No customer profile is linked to this account.");
        }

        for (Customer customer : listOfCustomers) {
            if (customerId.equals(customer.id)) {
                return ResponseEntity.ok(
                        new CustomerResponse(customer.id, customer.name, "Profile found")
                );
            }
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Your customer profile was not found.");
    }

}