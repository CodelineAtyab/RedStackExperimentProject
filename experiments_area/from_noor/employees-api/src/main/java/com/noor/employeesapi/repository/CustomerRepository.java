package com.noor.employeesapi.repository;

import com.noor.employeesapi.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, String> {

    boolean existsByEmail(String email);

    Customer findByEmail(String email);
}