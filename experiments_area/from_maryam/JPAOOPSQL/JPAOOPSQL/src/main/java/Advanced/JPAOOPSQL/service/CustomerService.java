package Advanced.JPAOOPSQL.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import Advanced.JPAOOPSQL.model.Customer;
import Advanced.JPAOOPSQL.repository.CustomerRepository;

import java.util.List;

@Service
public class CustomerService {

    private static final Logger logger = LoggerFactory.getLogger(CustomerService.class);

    @Autowired
    private CustomerRepository customerRepository;

    public Customer addCustomer(Customer customer) {
        logger.info("Adding a new customer: {}", customer.getName());
        return customerRepository.save(customer);
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    // to search for customers by name
    public List<Customer> searchCustomersByName(String text) {
        return customerRepository.searchByName(text);
    }

    public Customer getCustomer(String id) {
        Customer customer = customerRepository.findById(id).orElse(null);

        if (customer == null) {
            logger.warn("Customer not found with id: {}", id);
        }

        return customer;
    }

    public boolean deleteCustomer(String id) {

        Customer foundCustomer = getCustomer(id);

        if (foundCustomer == null) {
            return false;
        }

        customerRepository.delete(foundCustomer);
        return true;
    }

    public void deleteAllCustomers() {
        customerRepository.deleteAll();
    }
}