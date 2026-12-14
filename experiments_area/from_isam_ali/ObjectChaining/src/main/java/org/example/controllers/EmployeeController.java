package org.example.controllers;

import java.util.List;
import java.util.Optional;

import org.example.Employee;
import org.example.services.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    // 200, also when the list is empty
    @GetMapping
    public ResponseEntity<List<Employee>> getAll() {
        return ResponseEntity.ok(employeeService.getAll());
    }

    // 200, or 404 when the id in the path does not exist
    @GetMapping("/{id}")
    public ResponseEntity<?> getOne(@PathVariable String id) {
        Optional<Employee> found = employeeService.getOne(id);
        if (found.isPresent()) {
            return ResponseEntity.ok(found.get());
        }
        return notFound(id);
    }

    // 201, or 400 when id, name or role is missing/blank
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Employee employee) {
        if (isBlank(employee.getId())) {
            return badRequest("id is required");
        }
        if (isBlank(employee.getName())) {
            return badRequest("name is required");
        }
        if (isBlank(employee.getRole())) {
            return badRequest("role is required");
        }
        Employee created = employeeService.create(employee);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // 200, or 400 for a bad body (checked first), or 404 when the id in the path does not exist
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable String id, @RequestBody Employee updated) {
        if (isBlank(updated.getName())) {
            return badRequest("name is required");
        }
        if (isBlank(updated.getRole())) {
            return badRequest("role is required");
        }
        Optional<Employee> result = employeeService.update(id, updated);
        if (result.isPresent()) {
            return ResponseEntity.ok(result.get());
        }
        return notFound(id);
    }

    // 202 Accepted, or 404 when the id in the path does not exist
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteOne(@PathVariable String id) {
        if (employeeService.deleteOne(id)) {
            return ResponseEntity.status(HttpStatus.ACCEPTED).body("Employee " + id + " deleted");
        }
        return notFound(id);
    }

    // 202 Accepted, or 400 when ?confirm=true is missing
    @DeleteMapping
    public ResponseEntity<?> deleteAll(@RequestParam(required = false) String confirm) {
        if (!"true".equals(confirm)) {
            return badRequest("Nothing was deleted. Add ?confirm=true to delete all employees.");
        }
        employeeService.deleteAll();
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("All employees deleted");
    }

    private ResponseEntity<String> badRequest(String message) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(message);
    }

    private ResponseEntity<String> notFound(String id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Employee " + id + " not found");
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}