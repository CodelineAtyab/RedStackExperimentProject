package com.Employees.EmpAPI.Controller;

import com.Employees.EmpAPI.DTO.EmployeeRequest;
import com.Employees.EmpAPI.DTO.EmployeeResponse;
import com.Employees.EmpAPI.Models.Employees;
import com.Employees.EmpAPI.Service.EmployeeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/employees")
public class EmployeeController {
    private final EmployeeService employees;

    public EmployeeController(EmployeeService employees) {
        this.employees = employees;
    }

    @GetMapping
    public ResponseEntity<List<EmployeeResponse>> getEmp() {
        return ResponseEntity.ok(employees.findAll().stream().map(this::toResponse).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSpecific(@PathVariable String id) {
        Employees employee = employees.findById(id);
        if (employee == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Employee with ID " + id + " not found."));
        }
        return ResponseEntity.ok(toResponse(employee));
    }

    @PostMapping
    public ResponseEntity<?> newFeedback(@RequestBody EmployeeRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Validation failed", "errors", Map.of("name", "Employee name is required and cannot be blank.")));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(employees.create(request.name())));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable String id, @RequestBody EmployeeRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Validation failed", "errors", Map.of("name", "Employee name is required and cannot be blank.")));
        }
        Employees employee = employees.update(id, request.name());
        if (employee == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Cannot update. Employee with ID " + id + " not found."));
        }
        return ResponseEntity.ok(toResponse(employee));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        if (!employees.delete(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Cannot delete. Employee with ID " + id + " not found."));
        }
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<?> deleteAll(@RequestParam(required = false) Boolean confirm) {
        if (!Boolean.TRUE.equals(confirm)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Validation failed", "errors", Map.of("confirm", "Add ?confirm=true to delete all employees.")));
        }
        employees.deleteAll();
        return ResponseEntity.noContent().build();
    }

    private EmployeeResponse toResponse(Employees employee) {
        return new EmployeeResponse(employee.getId(), employee.getName());
    }
}
