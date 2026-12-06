package com.example.PractisingReadingRequest.repository;

import com.example.PractisingReadingRequest.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, String> {
    Customer findByUsername(String username);
}