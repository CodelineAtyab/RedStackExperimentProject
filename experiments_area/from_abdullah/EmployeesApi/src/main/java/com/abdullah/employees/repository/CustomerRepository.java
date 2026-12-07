package com.abdullah.employees.repository;

import com.abdullah.employees.Customer;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerRepository extends JpaRepository<Customer, String> {
    Optional<Customer> findByPracticeKey(String practiceKey);

    @Query("select c from Customer c where lower(c.name) like lower(:pattern) escape '!'")
    List<Customer> findByNamePattern(@Param("pattern") String pattern);
}
