package com.example.ServiceLayer.controller;

import com.example.ServiceLayer.model.Employee;
import com.example.ServiceLayer.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    // POST
    @PostMapping
    public ResponseEntity<Employee> addEmployee(@RequestBody Employee employee) {

        Employee newEmployee = employeeService.addEmployee(employee);

        return ResponseEntity.status(HttpStatus.CREATED).body(newEmployee);
    }

    // Get all employees
    @GetMapping
    public ResponseEntity<List<Employee>> getAllEmployees() {

        return ResponseEntity.ok(employeeService.getAllEmployees());
    }

    // Get employee by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getEmployee(@PathVariable String id) {

        Optional<Employee> employee = employeeService.getEmployee(id);

        if (employee.isPresent()) {
            return ResponseEntity.ok(employee.get());
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Employee " + id + " not found");
    }

    // PUT
    @PutMapping("/{id}")
    public ResponseEntity<?> updateEmployee(
            @PathVariable String id,
            @RequestBody Employee updatedEmployee) {

        Optional<Employee> employee =
                employeeService.updateEmployee(id, updatedEmployee);

        if (employee.isPresent()) {
            return ResponseEntity.ok(employee.get());
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Employee " + id + " not found");
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEmployee(@PathVariable String id) {

        Optional<Employee> employee = employeeService.deleteEmployee(id);

        if (employee.isPresent()) {
            return ResponseEntity.ok("Employee " + id + " deleted");
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Employee " + id + " not found");
    }

    // Delete all employees
    @DeleteMapping
    public ResponseEntity<String> deleteAllEmployees() {

        employeeService.deleteAllEmployees();

        return ResponseEntity.ok("All employees deleted");
    }
}