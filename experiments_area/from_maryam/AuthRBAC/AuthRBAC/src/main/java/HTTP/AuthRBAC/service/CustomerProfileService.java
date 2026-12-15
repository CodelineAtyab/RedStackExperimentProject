package HTTP.AuthRBAC.service;

import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class CustomerProfileService {

    private Map<String, String> customerIds = new HashMap<>();

    public CustomerProfileService() {
        customerIds.put("customer1", "C001");
        customerIds.put("customer2", "C002");
    }

    public String getCustomerId(String username) {
        return customerIds.get(username);
    }
}