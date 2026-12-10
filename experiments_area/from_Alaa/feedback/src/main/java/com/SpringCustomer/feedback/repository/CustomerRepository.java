package com.SpringCustomer.feedback.repository;

import com.SpringCustomer.feedback.models.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, String> {

    @Query("select c from Customer c where c.name LIKE CONCAT('%', :text, '%')")
    List<Customer> getCustomerSpecificName(@Param("text") String text);

}