package com.employee.api.controllers;

import com.employee.api.models.Employee;
import com.employee.api.services.EmployeeServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Optional;

@RestController
@RequestMapping (path = "/employees")
public class EmployeeControllers {
    @Autowired
    EmployeeServices employeeService;

    // 201 Created + the created employee
    @PostMapping
    public ResponseEntity<Employee> addEmployee(@RequestBody Employee newEmployee) {
        Employee created = employeeService.addEmployee(newEmployee);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // 200 + list (an empty list is still 200)
    @GetMapping
    public ResponseEntity<ArrayList<Employee>> getListEmployee() {
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }

    // 200 + employee, or 404 + message
    @GetMapping(path = "/{id}")
    public ResponseEntity<?> getEmployeeById(@PathVariable String id) {
        Optional<Employee> employee = employeeService.getEmployeeById(id);
        if (employee.isPresent()) {
            return ResponseEntity.ok(employee.get());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Employee " + id + " not found");
    }

    // 200 + updated employee, or 404 + message
    @PutMapping(path = "/{id}")
    public ResponseEntity<?> updateEmployee(@PathVariable String id,
                                            @RequestBody Employee updateEmployee) {
        Optional<Employee> updated = employeeService.updateEmployee(id, updateEmployee);
        if (updated.isPresent()) {
            return ResponseEntity.ok(updated.get());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Employee " + id + " not found");
    }

    // 200 + message, or 404 + message
    @DeleteMapping(path = "/{id}")
    public ResponseEntity<String> deleteEmployee(@PathVariable String id) {
        if (employeeService.deleteEmployee(id)) {
            return ResponseEntity.ok("Employee " + id + " deleted");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Employee " + id + " not found");
    }

    // 200 + message, or 400 if confirm is missing (kept from Part 1)
    @DeleteMapping
    public ResponseEntity<String> deleteAllEmployees(
            @RequestParam(defaultValue = "false") boolean confirm) {

        if (!confirm) {
            return ResponseEntity.badRequest()
                    .body("Deletion not allowed. Please use ?confirm=true to delete all employees.");
        }

        employeeService.deleteAllEmployees();
        return ResponseEntity.ok("All employees have been deleted successfully.");
    }
}
