
package JPA.SwaggerOracle.repository;

import JPA.SwaggerOracle.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, String> {
}
