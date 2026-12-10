package com.example.DTO.Repository;

import com.example.DTO.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, String> {
    @Query("SELECT c FROM Customer c WHERE c.name LIKE %:text%")
    List<Customer> searchByName(@Param("text") String text);
}