package com.employee.api.services;

import com.employee.api.models.Employee;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Optional;

@Service
public class EmployeeServices {
    private final ArrayList<Employee> employees = new ArrayList<>();

    public Employee addEmployee(Employee newEmployee) {
        employees.add(newEmployee);
        return newEmployee;
    }

    public ArrayList<Employee> getAllEmployees() {
        return employees;
    }

    // Empty Optional means "not found"
    public Optional<Employee> getEmployeeById(String id) {
        return employees.stream().filter(e -> e.id.equals(id)).findFirst();
    }

    // Empty Optional means "not found"
    public Optional<Employee> updateEmployee(String id, Employee updatedEmployee) {
        Optional<Employee> existing = getEmployeeById(id);
        if (existing.isPresent()) {
            existing.get().name = updatedEmployee.name;
        }
        return existing;
    }

    // true if an employee was removed, false if the id did not exist
    public boolean deleteEmployee(String id) {
        Employee employee = getEmployeeById(id).orElse(null);
        if (employee != null ) {
            employees.remove(employee);
            return true;
        }
        return false;
    }

    public void deleteAllEmployees() {
        employees.clear();
    }
}
