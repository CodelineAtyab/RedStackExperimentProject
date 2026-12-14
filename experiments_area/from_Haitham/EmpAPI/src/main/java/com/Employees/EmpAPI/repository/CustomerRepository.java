package com.Employees.EmpAPI.repository;

import com.Employees.EmpAPI.Models.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, String> {
    Optional<Customer> findByProfileKey(String profileKey);

    boolean existsByProfileKey(String profileKey);

    @Query("select c from Customer c where lower(c.name) like concat(concat('%', lower(:text)), '%')")
    List<Customer> searchByName(@Param("text") String text);

}
