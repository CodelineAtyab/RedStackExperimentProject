package com.redstack.swaggerjpaoracle.repository;

import com.redstack.swaggerjpaoracle.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, String> {

    //Finds a customer using their username
    Customer findByUsername(String username);
}