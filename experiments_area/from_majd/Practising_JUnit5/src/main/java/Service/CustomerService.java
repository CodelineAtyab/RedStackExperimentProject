
package Service;

import com.example.Service.Customer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

@Service
public class CustomerService {

    public ArrayList<Customer> alCustomer = new ArrayList<>();

    public Optional<Customer> getCustomerById(String id) {
        return alCustomer.stream()
                .filter(customer -> customer.id != null && customer.id.equals(id))
                .findFirst();
    }

    public Customer registerNewCustomer(Customer customer) {
        customer.id = UUID.randomUUID().toString();

        alCustomer.add(customer);

        return customer;
    }
}
