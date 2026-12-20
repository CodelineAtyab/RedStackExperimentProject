package com.example.employee_api.repository;

import java.util.Optional;
import java.util.List;

import com.example.employee_api.Model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerRepository extends JpaRepository<Customer, String> {
    @Query("SELECT customer FROM Customer customer WHERE customer.profileUsername = :profileUsername")
    Optional<Customer> findByProfileUsername(@Param("profileUsername") String profileUsername);

    // Match the supplied text anywhere in the customer's name, ignoring case.
    @Query("SELECT customer FROM Customer customer WHERE LOWER(customer.name) LIKE LOWER(CONCAT('%', CONCAT(:text, '%')))")
    List<Customer> searchByName(@Param("text") String text);
}
