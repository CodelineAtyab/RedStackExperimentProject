package com.example.employee_api.repository;

import java.util.Optional;

import com.example.employee_api.Model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerRepository extends JpaRepository<Customer, String> {
    @Query("SELECT customer FROM Customer customer WHERE customer.profileUsername = :profileUsername")
    Optional<Customer> findByProfileUsername(@Param("profileUsername") String profileUsername);
}
