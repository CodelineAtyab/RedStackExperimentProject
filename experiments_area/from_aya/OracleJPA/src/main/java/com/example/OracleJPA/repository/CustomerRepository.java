package com.example.OracleJPA.repository;

import com.example.OracleJPA.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, String> {

    @Query("select c from Customer c where c.username = :username")
    Customer findByUsername(@Param("username") String username);//find customer -->username

    @Query("select c from Customer c where lower(c.name) like concat(concat('%', lower(:text)), '%')")
    List<Customer> searchCustomersByName(@Param("text") String text);//search customer whose(name) have  this text
}