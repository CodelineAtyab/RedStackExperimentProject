package com.reddesk.desk_api.Service;

import com.reddesk.desk_api.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomerServiceTest {

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService();
    }

    @Test
    void addCustomer_validCustomer_addsCustomer() {
        Customer customer = new Customer();
        customer.id = "1";
        customer.name = "Kumail";

        Customer result = customerService.addCustomer(customer);

        assertSame(customer, result);
        assertEquals(1, customerService.getAllCustomers().size());
    }

    @Test
    void getAllCustomers_customersExist_returnsAllCustomers() {
        Customer customer1 = new Customer();
        customer1.id = "1";
        customer1.name = "Kumail";

        Customer customer2 = new Customer();
        customer2.id = "2";
        customer2.name = "Ali";

        customerService.addCustomer(customer1);
        customerService.addCustomer(customer2);

        assertEquals(2, customerService.getAllCustomers().size());
    }


    @Test
    void getCustomerById_existingId_returnsCustomer() {
        Customer customer = new Customer();
        customer.id = "1";
        customer.name = "Kumail";

        customerService.addCustomer(customer);

        assertNotNull(customerService.getCustomerById("1").orElse(null));
        assertSame(customer, customerService.getCustomerById("1").get());
    }

    @Test
    void getCustomerById_unknownId_returnsEmpty() {
        assertTrue(customerService.getCustomerById("999").isEmpty());
    }
}
