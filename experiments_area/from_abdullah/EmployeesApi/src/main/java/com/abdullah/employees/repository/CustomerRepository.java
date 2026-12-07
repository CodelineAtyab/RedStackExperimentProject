package com.abdullah.employees.repository;

import com.abdullah.employees.Customer;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, String> {
    Optional<Customer> findByPracticeKey(String practiceKey);
}
