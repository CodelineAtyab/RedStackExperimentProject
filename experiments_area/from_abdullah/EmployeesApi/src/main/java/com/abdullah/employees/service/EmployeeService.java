package com.abdullah.employees.service;

import com.abdullah.employees.Employee;
import com.abdullah.employees.repository.EmployeeRepository;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeService {

    private final EmployeeRepository employees;

    public EmployeeService(EmployeeRepository employees) {
        this.employees = employees;
    }

    public Employee addEmployee(Employee employee) {
        return employees.save(employee);
    }

    public List<Employee> getAllEmployees() {
        return employees.findAll();
    }

    public Employee getEmployee(String id) {
        return employees.findById(id).orElse(null);
    }

    @Transactional
    public Employee updateEmployee(String id, Employee updatedEmployee) {
        Employee employee = getEmployee(id);
        if (employee == null) {
            return null;
        }
        employee.setName(updatedEmployee.getName());
        return employees.save(employee);
    }

    @Transactional
    public boolean deleteEmployee(String id) {
        Employee employee = getEmployee(id);
        if (employee == null) {
            return false;
        }
        employees.delete(employee);
        return true;
    }

    public boolean deleteAllEmployees(String confirm) {
        if (!"true".equals(confirm)) {
            return false;
        }
        employees.deleteAllInBatch();
        return true;
    }
}
