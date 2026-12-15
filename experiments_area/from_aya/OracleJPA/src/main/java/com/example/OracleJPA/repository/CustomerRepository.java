package com.example.OracleJPA.repository;

import com.example.OracleJPA.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, String> {
    @Query("select c from Customer c where c.username = :username")//find customer --> using username
    Customer findByUsername(@Param("username") String username);//pass usernsme to the query
}
