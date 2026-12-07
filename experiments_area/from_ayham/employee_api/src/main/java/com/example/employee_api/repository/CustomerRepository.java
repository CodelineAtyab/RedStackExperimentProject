package com.example.employee_api.repository;

import java.util.Optional;

import com.example.employee_api.Model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, String> {
    Optional<Customer> findByProfileUsername(String profileUsername);
}
