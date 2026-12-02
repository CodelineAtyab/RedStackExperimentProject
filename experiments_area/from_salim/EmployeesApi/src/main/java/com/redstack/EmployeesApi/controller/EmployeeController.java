package com.redstack.EmployeesApi.controller;

import com.redstack.EmployeesApi.model.Employee;
import com.redstack.EmployeesApi.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @GetMapping
    public ResponseEntity<List<Employee>> getAllEmployees() {
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getEmployeeById(@PathVariable String id) {
        Optional<Employee> employee = employeeService.getEmployeeById(id);

        if (employee.isEmpty()) {
            return notFound(id);
        }

        return ResponseEntity.ok(employee.get());
    }

    @PostMapping
    public ResponseEntity<?> createEmployee(@RequestBody Employee employee) {

        if (employee == null || employee.id == null || employee.id.isBlank()) {
            return badRequest("Employee ID is required");
        }

        if (employee.name == null || employee.name.isBlank()) {
            return badRequest("Employee name is required");
        }

        Employee createdEmployee = employeeService.createEmployee(employee);

        return ResponseEntity.status(HttpStatus.CREATED).body(createdEmployee);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> updateEmployee(@PathVariable String id, @RequestBody Employee updatedEmployee) {

        if (updatedEmployee == null || updatedEmployee.name == null || updatedEmployee.name.isBlank()) {
            return badRequest("Employee name is required");
        }

        Optional<Employee> employee = employeeService.updateEmployee(id, updatedEmployee);

        if (employee.isEmpty()) {
            return notFound(id);
        }

        return ResponseEntity.ok(employee.get());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEmployee(@PathVariable String id) {
        Optional<Employee> employee = employeeService.deleteEmployee(id);

        if (employee.isEmpty()) {
            return notFound(id);
        }

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(Map.of("message", "Employee " + id + " deleted"));
    }

    @DeleteMapping
    public ResponseEntity<?> deleteAllEmployees(@RequestParam(required = false) String confirm) {

        boolean deleted = employeeService.deleteAllEmployees(confirm);

        if (!deleted) {
            return badRequest("Nothing deleted. Add ?confirm=true to confirm.");
        }

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(Map.of("message", "All employees deleted"));
    }

    private ResponseEntity<Map<String, String>> notFound(String id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Employee " + id + " not found"));
    }

    private ResponseEntity<Map<String, String>> badRequest(String message) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", message));
    }
}