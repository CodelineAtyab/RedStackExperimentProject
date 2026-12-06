package com.Employees.EmpAPI.repository;

import com.Employees.EmpAPI.Models.Employees;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employees, String> {
}
