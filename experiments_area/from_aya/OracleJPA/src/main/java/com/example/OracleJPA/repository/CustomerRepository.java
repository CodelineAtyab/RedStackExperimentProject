
package com.example.OracleJPA.repository;

import com.example.OracleJPA.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, String> {

    Customer findByUsername(String username);
}
