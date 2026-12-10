package com.redstack.feedbackcrudcustomerlink.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.redstack.feedbackcrudcustomerlink.model.Customer;

public interface CustomerRepository extends JpaRepository<Customer, String> {
}
