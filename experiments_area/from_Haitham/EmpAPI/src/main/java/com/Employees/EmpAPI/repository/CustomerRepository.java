package com.Employees.EmpAPI.repository;

import com.Employees.EmpAPI.Models.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, String> {
    Optional<Customer> findByProfileKey(String profileKey);

    boolean existsByProfileKey(String profileKey);

}
