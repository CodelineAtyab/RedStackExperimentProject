
package Service;

import Service.CustomerService;
import com.example.Service.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CustomerServiceTest {

    private CustomerService customerService;

    @BeforeEach
    public void setUp() {
        customerService = new CustomerService();
    }

    @Test
    public void getCustomerById_existingId_returnsCustomer() {
        Customer customer = new Customer();
        customer.id = "1";
        customer.name = "Noah";

        customerService.alCustomer.add(customer);

        assertTrue(customerService.getCustomerById("1").isPresent());
        assertEquals("Noah", customerService.getCustomerById("1").get().name);
        assertEquals("1", customerService.getCustomerById("1").get().id);
        assertSame(customer, customerService.getCustomerById("1").get());
        assertEquals(1, customerService.alCustomer.size());
    }

    @Test
    public void getCustomerById_nonExistingId_returnsEmpty() {
        assertTrue(customerService.getCustomerById("999").isEmpty());
        assertFalse(customerService.getCustomerById("999").isPresent());
        assertEquals(0, customerService.alCustomer.size());
    }

    @Test
    public void registerNewCustomer_validCustomer_addsCustomer() {
        Customer customer = new Customer();
        customer.name = "Noah";

        Customer result = customerService.registerNewCustomer(customer);

        assertEquals(1, customerService.alCustomer.size());
        assertSame(customer, result);
        assertNotNull(customer.id);
        assertFalse(customer.id.isBlank());
        assertTrue(customerService.getCustomerById(customer.id).isPresent());
        assertEquals("Noah", result.name);
        assertEquals(customer.id, result.id);
        assertSame(customer, customerService.alCustomer.get(0));
    }
}
