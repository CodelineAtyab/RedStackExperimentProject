package com.redstack.jpaqueryoopdml.repository;

import com.redstack.jpaqueryoopdml.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, String> {

    // Finds a customer using their username
    @Query("SELECT c FROM Customer c WHERE c.username = :username")
    Customer findByUsername(@Param("username") String username);

    // Search for customers whose name contains the given text
    @Query("SELECT c FROM Customer c WHERE LOWER(c.name) LIKE CONCAT(CONCAT('%', LOWER(:text)), '%')")
    List<Customer> searchCustomersByName(@Param("text") String text);
}