package Tests.JUnitTests;



import Tests.JUnitTests.model.Customer;
import Tests.JUnitTests.service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CustomerServiceTest {

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService();
    }

    @Test
    void addCustomer_newCustomer_addsToList() {

        Customer customer = new Customer();

        Customer result = customerService.addCustomer(customer);

        assertNotNull(result);
        assertEquals("1", result.getId());
        assertEquals(1, customerService.customers.size());
    }

    @Test
    void getAllCustomers_emptyList_returnsEmptyList() {

        assertNotNull(customerService.getAllCustomers());
        assertTrue(customerService.getAllCustomers().isEmpty());
    }

    @Test
    void getCustomer_existingId_returnsCustomer() {

        Customer customer = new Customer();

        customerService.addCustomer(customer);

        Customer result = customerService.getCustomer("1");

        assertSame(customer, result);
    }

    @Test
    void getCustomer_unknownId_returnsNull() {

        Customer result = customerService.getCustomer("999");

        assertNull(result);
    }
}
