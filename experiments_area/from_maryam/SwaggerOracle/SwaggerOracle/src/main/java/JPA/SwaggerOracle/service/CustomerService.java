
package JPA.SwaggerOracle.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import JPA.SwaggerOracle.model.Customer;
import JPA.SwaggerOracle.repository.CustomerRepository;

import java.util.List;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    public Customer addCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer getCustomer(String id) {
        return customerRepository.findById(id).orElse(null);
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
