package HTTP.AuthRBAC.controller;

import HTTP.AuthRBAC.model.Customer;
import HTTP.AuthRBAC.dto.CustomerResponse;
import HTTP.AuthRBAC.service.CustomerService;
import HTTP.AuthRBAC.service.CustomerProfileService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CustomerProfileController {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private CustomerProfileService customerProfileService;

    @GetMapping("/customers/profile")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CustomerResponse> getProfile(Authentication authentication) {

        String username = authentication.getName();

        String customerId = customerProfileService.getCustomerId(username);

        Customer customer = customerService.getCustomer(customerId);

        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        CustomerResponse response = new CustomerResponse(
                customer.getId(),
                customer.getName()
        );

        return ResponseEntity.ok(response);
    }
}