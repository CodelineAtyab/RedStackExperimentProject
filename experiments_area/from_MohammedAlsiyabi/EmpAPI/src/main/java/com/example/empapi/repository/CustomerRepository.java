package com.example.empapi.repository;

import com.example.empapi.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, String> {
    Customer findByCode(String code);

    @Query("select c from Customer c where lower(c.name) like lower(concat('%', :text, '%'))")
    List<Customer> searchByNameContaining(@Param("text") String text);
}
