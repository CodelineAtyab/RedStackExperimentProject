package com.example.ServiceLayer.service;

import com.example.ServiceLayer.model.Employee;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {

    private List<Employee> employees = new ArrayList<>();

    // POST
    public Employee addEmployee(Employee employee) {
        employees.add(employee);
        return employee;
    }

    // Get all employees
    public List<Employee> getAllEmployees() {
        return employees;
    }

    // Get employee by ID
    public Optional<Employee> getEmployee(String id) {
        return employees.stream()
                .filter(employee -> employee.getId().equals(id))
                .findFirst();
    }

    // PUT
    public Optional<Employee> updateEmployee(String id, Employee updatedEmployee) {

        Optional<Employee> foundEmployee = getEmployee(id);

        if (foundEmployee.isPresent()) {
            Employee employee = foundEmployee.get();
            employee.setName(updatedEmployee.getName());
            return Optional.of(employee);
        }

        return Optional.empty();
    }

    // DELETE
    public Optional<Employee> deleteEmployee(String id) {

        Optional<Employee> foundEmployee = getEmployee(id);

        if (foundEmployee.isPresent()) {
            Employee employee = foundEmployee.get();
            employees.remove(employee);
            return Optional.of(employee);
        }

        return Optional.empty();
    }

    // Delete all employees
    public void deleteAllEmployees() {
        employees.clear();
    }
}