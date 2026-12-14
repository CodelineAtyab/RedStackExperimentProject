package Advanced.JPAOOPSQL.repository;


import Advanced.JPAOOPSQL.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, String> {

    // her to search for customers whose names contain the given text
    @Query("SELECT c FROM Customer c WHERE c.name LIKE %:text%")
    List<Customer> searchByName(@Param("text") String text);
}