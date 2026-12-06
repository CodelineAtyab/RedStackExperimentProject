package com.redstack.EmployeesApi.repository;

import com.redstack.EmployeesApi.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, String> {
}