package com.example.employee_api.Service;

import java.util.List;
import java.util.Optional;

import com.example.employee_api.Model.Employee;
import com.example.employee_api.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EmployeeService {
    private final EmployeeRepository employeeRepository;

    @Autowired
    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public Optional<Employee> getEmployeeById(String id) {
        return employeeRepository.findById(id);
    }

    public Employee createEmployee(Employee newEmployee) {
        newEmployee.setId(null);
        return employeeRepository.save(newEmployee);
    }

    public Optional<Employee> updateEmployee(String id, Employee updatedEmployee) {
        Optional<Employee> existingEmployee = employeeRepository.findById(id);
        if (existingEmployee.isEmpty()) {
            return Optional.empty();
        }

        Employee employee = existingEmployee.get();
        employee.setName(updatedEmployee.getName());
        return Optional.of(employeeRepository.save(employee));
    }

    public Optional<Employee> deleteEmployee(String id) {
        Optional<Employee> employee = employeeRepository.findById(id);
        if (employee.isPresent()) {
            employeeRepository.delete(employee.get());
        }
        return employee;
    }

    public String deleteAllEmployees(boolean confirm) {
        if (!confirm) {
            return "Deletion cancelled. Send confirm=true to delete all employees.";
        }

        employeeRepository.deleteAll();
        return "All employees deleted successfully.";
    }
}
