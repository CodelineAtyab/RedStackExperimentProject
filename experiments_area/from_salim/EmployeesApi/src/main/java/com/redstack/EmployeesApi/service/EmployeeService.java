package com.redstack.EmployeesApi.service;

import com.redstack.EmployeesApi.model.Employee;
import com.redstack.EmployeesApi.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {
    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public Optional<Employee> getEmployeeById(String id) {
        return employeeRepository.findById(id);
    }

    public Employee createEmployee(Employee employee) {
        return employeeRepository.save(employee);
    }

    public Optional<Employee> updateEmployee(String id, Employee changes) {
        return employeeRepository.findById(id).map(employee -> {
            employee.setName(changes.getName());
            return employeeRepository.save(employee);
        });
    }

    public Optional<Employee> deleteEmployee(String id) {
        return employeeRepository.findById(id).map(employee -> {
            employeeRepository.delete(employee);
            return employee;
        });
    }

    public boolean deleteAllEmployees(String confirm) {
        if (!"true".equals(confirm)) {
            return false;
        }

        employeeRepository.deleteAll();
        return true;
    }
}