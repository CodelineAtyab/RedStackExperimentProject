package com.redstack.EmployeesApi.repository;

import com.redstack.EmployeesApi.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, String> {
}