package com.dto.objectchaining.service;

import com.dto.objectchaining.dto.CustomerRequest;
import com.dto.objectchaining.dto.CustomerResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CustomerServiceTest {

    private CustomerService customerService;

    @BeforeEach
    public void setUp() {
        customerService = new CustomerService();
    }

    @Test
    public void addCustomer_validCustomer_returns201() {

        CustomerRequest request = new CustomerRequest();
        request.name = "Sara";

        ResponseEntity<CustomerResponse> response =
                customerService.addCustomer(request);

        assertEquals(201, response.getStatusCode().value());
    }

    @Test
    public void addCustomer_validCustomer_generatesId() {

        CustomerRequest request = new CustomerRequest();
        request.name = "Sara";

        ResponseEntity<CustomerResponse> response =
                customerService.addCustomer(request);

        CustomerResponse body = response.getBody();

        assertNotNull(body);
        assertNotNull(body.customerId);
    }

    @Test
    public void addCustomer_validCustomer_returnsName() {

        CustomerRequest request = new CustomerRequest();
        request.name = "Sara";

        ResponseEntity<CustomerResponse> response =
                customerService.addCustomer(request);

        CustomerResponse body = response.getBody();

        assertNotNull(body);
        assertEquals("Sara", body.name);
    }

    @Test
    public void addCustomer_validCustomer_returnsMessage() {

        CustomerRequest request = new CustomerRequest();
        request.name = "Sara";

        ResponseEntity<CustomerResponse> response =
                customerService.addCustomer(request);

        CustomerResponse body = response.getBody();

        assertNotNull(body);
        assertEquals("Created", body.message);
    }

    @Test
    public void getAllCustomers_emptyList_returnsEmptyList() {

        ResponseEntity<List<CustomerResponse>> response =
                customerService.getAllCustomers();

        List<CustomerResponse> body = response.getBody();

        assertNotNull(body);
        assertTrue(body.isEmpty());
    }

    @Test
    public void getAllCustomers_afterAdding_returnsOneCustomer() {

        CustomerRequest request = new CustomerRequest();
        request.name = "Sara";

        customerService.addCustomer(request);

        ResponseEntity<List<CustomerResponse>> response =
                customerService.getAllCustomers();

        List<CustomerResponse> body = response.getBody();

        assertNotNull(body);
        assertEquals(1, body.size());
    }

    @Test
    public void getCustomer_existingId_returns200() {

        CustomerRequest request = new CustomerRequest();
        request.name = "Sara";

        ResponseEntity<CustomerResponse> created =
                customerService.addCustomer(request);

        CustomerResponse body = created.getBody();

        assertNotNull(body);

        String id = body.customerId;

        ResponseEntity<CustomerResponse> response =
                customerService.getCustomer(id);

        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    public void getCustomer_existingId_returnsMessage() {

        CustomerRequest request = new CustomerRequest();
        request.name = "Sara";

        ResponseEntity<CustomerResponse> created =
                customerService.addCustomer(request);

        CustomerResponse createdBody = created.getBody();

        assertNotNull(createdBody);

        String id = createdBody.customerId;

        ResponseEntity<CustomerResponse> response =
                customerService.getCustomer(id);

        CustomerResponse body = response.getBody();

        assertNotNull(body);
        assertEquals("Customer exists", body.message);
    }

    @Test
    public void getCustomer_unknownId_returns404() {

        ResponseEntity<CustomerResponse> response =
                customerService.getCustomer("99");

        assertEquals(404, response.getStatusCode().value());
    }

    @Test
    public void getCustomer_unknownId_returnsMessage() {

        ResponseEntity<CustomerResponse> response =
                customerService.getCustomer("99");

        CustomerResponse body = response.getBody();

        assertNotNull(body);
        assertEquals("Customer 99 not found", body.message);
    }

    @Test
    public void customerExists_existingId_returnsTrue() {

        CustomerRequest request = new CustomerRequest();
        request.name = "Sara";

        ResponseEntity<CustomerResponse> created =
                customerService.addCustomer(request);

        CustomerResponse body = created.getBody();

        assertNotNull(body);

        String id = body.customerId;

        boolean result = customerService.customerExists(id);

        assertTrue(result);
    }

    @Test
    public void customerExists_unknownId_returnsFalse() {

        boolean result = customerService.customerExists("99");

        assertFalse(result);
    }

    @Test
    public void customerExists_nullId_returnsFalse() {

        boolean result = customerService.customerExists(null);

        assertFalse(result);
    }

    @Test
    public void customerExists_nullId_doesNotThrow() {

        assertDoesNotThrow(() ->
                customerService.customerExists(null));
    }
}