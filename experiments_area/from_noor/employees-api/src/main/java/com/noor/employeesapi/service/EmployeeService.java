package com.noor.employeesapi.service;

import com.noor.employeesapi.model.Employee;
import com.noor.employeesapi.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    // GET all employees
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    // GET employee by ID
    public Employee getEmployeeById(int id) {
        return employeeRepository.findById(id).orElse(null);
    }

    // POST create employee
    public Employee addEmployee(Employee employee) {
        if (employeeRepository.existsById(employee.getId())) {
            return null;
        }

        return employeeRepository.save(employee);
    }

    // PUT update employee
    public Employee updateEmployee(int id, Employee updatedEmployee) {
        Employee employee = getEmployeeById(id);

        if (employee == null) {
            return null;
        }

        employee.setName(updatedEmployee.getName());
        employee.setDepartment(updatedEmployee.getDepartment());

        return employeeRepository.save(employee);
    }

    // DELETE employee
    public String deleteEmployee(int id) {
        if (employeeRepository.existsById(id)) {
            employeeRepository.deleteById(id);
            return "Employee deleted successfully";
        }

        return "Employee not found";
    }

    // DELETE all employees
    public String deleteAllEmployees() {
        employeeRepository.deleteAll();
        return "All employees deleted successfully";
    }
}