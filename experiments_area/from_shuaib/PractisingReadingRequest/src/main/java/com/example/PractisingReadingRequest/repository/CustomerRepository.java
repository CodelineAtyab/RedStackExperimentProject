package com.example.PractisingReadingRequest.repository;

import com.example.PractisingReadingRequest.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, String> {

    Customer findByUsername(String username);

    @Query("SELECT c FROM Customer c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :text, '%'))")
    List<Customer> searchByName(@Param("text") String text);
}