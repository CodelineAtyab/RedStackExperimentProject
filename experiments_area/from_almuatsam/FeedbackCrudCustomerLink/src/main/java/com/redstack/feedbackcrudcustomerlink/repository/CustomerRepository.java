package com.redstack.feedbackcrudcustomerlink.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.redstack.feedbackcrudcustomerlink.model.Customer;

public interface CustomerRepository extends JpaRepository<Customer, String> {

    @Query("SELECT c FROM Customer c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :text, '%'))")
    List<Customer> searchByName(@Param("text") String text);
}
