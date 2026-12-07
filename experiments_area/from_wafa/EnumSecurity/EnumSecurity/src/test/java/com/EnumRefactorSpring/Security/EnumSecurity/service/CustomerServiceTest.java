package com.EnumRefactorSpring.Security.EnumSecurity.service;

import com.EnumRefactorSpring.Security.EnumSecurity.dto.CustomerRequest;
import com.EnumRefactorSpring.Security.EnumSecurity.dto.CustomerResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CustomerServiceTest {

    private CustomerService customerService;

    @BeforeEach
    public void setUp() {
        customerService = new CustomerService();
    }

    @Test
    public void addCustomer_validCustomer_returnsCustomer() {

        CustomerRequest request = new CustomerRequest();
        request.name = "Sara";

        CustomerResponse response =
                customerService.addCustomer(request);

        assertNotNull(response);
    }

    @Test
    public void addCustomer_validCustomer_generatesId() {

        CustomerRequest request = new CustomerRequest();
        request.name = "Sara";

        CustomerResponse response =
                customerService.addCustomer(request);

        assertNotNull(response);
        assertNotNull(response.customerId);
    }

    @Test
    public void addCustomer_validCustomer_returnsName() {

        CustomerRequest request = new CustomerRequest();
        request.name = "Sara";

        CustomerResponse response =
                customerService.addCustomer(request);

        assertNotNull(response);
        assertEquals("Sara", response.name);
    }

    @Test
    public void addCustomer_validCustomer_returnsMessage() {

        CustomerRequest request = new CustomerRequest();
        request.name = "Sara";

        CustomerResponse response =
                customerService.addCustomer(request);

        assertNotNull(response);
        assertEquals("Created", response.message);
    }

    @Test
    public void getAllCustomers_emptyList_returnsEmptyList() {

        List<CustomerResponse> response =
                customerService.getAllCustomers();

        assertNotNull(response);
        assertTrue(response.isEmpty());
    }

    @Test
    public void getAllCustomers_afterAdding_returnsOneCustomer() {

        CustomerRequest request = new CustomerRequest();
        request.name = "Sara";

        customerService.addCustomer(request);

        List<CustomerResponse> response =
                customerService.getAllCustomers();

        assertNotNull(response);
        assertEquals(1, response.size());
    }

    @Test
    public void getCustomer_existingId_returnsCustomer() {

        CustomerRequest request = new CustomerRequest();
        request.name = "Sara";

        CustomerResponse created =
                customerService.addCustomer(request);

        assertNotNull(created);

        String id = created.customerId;

        CustomerResponse response =
                customerService.getCustomer(id);

        assertNotNull(response);
        assertEquals(id, response.customerId);
    }

    @Test
    public void getCustomer_existingId_returnsMessage() {

        CustomerRequest request = new CustomerRequest();
        request.name = "Sara";

        CustomerResponse created =
                customerService.addCustomer(request);

        assertNotNull(created);

        String id = created.customerId;

        CustomerResponse response =
                customerService.getCustomer(id);

        assertNotNull(response);
        assertEquals("Customer exists", response.message);
    }

    @Test
    public void getCustomer_unknownId_returnsNull() {

        CustomerResponse response =
                customerService.getCustomer("99");

        assertNull(response);
    }

    @Test
    public void getCustomer_unknownId_doesNotThrow() {

        assertDoesNotThrow(() ->
                customerService.getCustomer("99"));
    }

    @Test
    public void customerExists_existingId_returnsTrue() {

        CustomerRequest request = new CustomerRequest();
        request.name = "Sara";

        CustomerResponse created =
                customerService.addCustomer(request);

        assertNotNull(created);

        String id = created.customerId;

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