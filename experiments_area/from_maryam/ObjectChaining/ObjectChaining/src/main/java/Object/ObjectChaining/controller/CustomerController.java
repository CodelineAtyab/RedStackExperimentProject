package Object.ObjectChaining.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import Object.ObjectChaining.model.Customer;
import Object.ObjectChaining.service.CustomerService;
import Object.ObjectChaining.dto.CustomerRequest;
import Object.ObjectChaining.dto.CustomerResponse;
import java.util.ArrayList;
import java.util.List;

//CustomerController >> used to receiving requests from Postman or any client and handling Customer data.
@RestController    //tell spring that this class handles HTTP requests and returns data

// @RequestMapping("/customers")>> to defin the url for this controller
@RequestMapping("/customers")
public class  CustomerController {

    //  @Autowired >>> injects CustomerService into CustomerController so we can use its methods>> copy
    @Autowired
    private CustomerService customerService;

    @PostMapping
    public ResponseEntity<CustomerResponse> addCustomer(
            @RequestBody CustomerRequest request) {

        //convert the request DTO into a customer model object
        Customer customer = new Customer(
                null,
                request.getName()
        );

        // in this part >> converts the model into a response DTO and uses method chaining
        Customer savedCustomer = customerService.addCustomer(customer);
        CustomerResponse response = new CustomerResponse(
                savedCustomer.getId(),
                savedCustomer.getName()).setCustomerId(savedCustomer.getId());


        return ResponseEntity.status(201).body(response);

    }
    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {

        List<CustomerResponse> responseList = new ArrayList<>();

        // use loops through all customers returned by the Service
        for (Customer customer : customerService.getAllCustomers()) {

            // then dey id and name from model and response to dto
            CustomerResponse response = new CustomerResponse(
                    customer.getId(),
                    customer.getName());

            responseList.add(response);
        }

        return ResponseEntity.ok(responseList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomer(
            @PathVariable String id) {

        // send the id to service to searching customer
        Customer customer = customerService.getCustomer(id);

        if (customer == null) {
            return ResponseEntity.notFound().build();
        }

        // if the customer found convert the data for customer from model to the dto response
        CustomerResponse response = new CustomerResponse(
                customer.getId(),
                customer.getName());

        return ResponseEntity.ok(response);
    }
}



