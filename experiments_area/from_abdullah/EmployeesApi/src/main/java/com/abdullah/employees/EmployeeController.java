package com.abdullah.employees;

import com.abdullah.employees.service.EmployeeService;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private static final Logger log = LoggerFactory.getLogger(EmployeeController.class);

    @Autowired
    private EmployeeService employeeService;

    @PostMapping
    public ResponseEntity<?> addEmployee(
            @RequestBody(required = false) Employee employee) {
        if (employee == null || employee.getName() == null || employee.getName().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "name is required"));
        }

        Employee createdEmployee = employeeService.addEmployee(employee);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdEmployee);
    }

    @GetMapping
    public ResponseEntity<List<Employee>> getAllEmployees() {
        List<Employee> employees = employeeService.getAllEmployees();
        log.info("Employee list returned {} results", employees.size());
        return ResponseEntity.ok(employees);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getEmployee(
            @PathVariable("id") String id) {

        Employee employee = employeeService.getEmployee(id);

        if (employee == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Employee " + id + " not found"));
        }

        return ResponseEntity.ok(employee);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateEmployee(
            @PathVariable("id") String id,
            @RequestBody(required = false) Employee updatedEmployee) {
        if (updatedEmployee == null || updatedEmployee.getName() == null
                || updatedEmployee.getName().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "name is required"));
        }

        Employee employee =
                employeeService.updateEmployee(id, updatedEmployee);

        if (employee == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Employee " + id + " not found"));
        }

        return ResponseEntity.ok(employee);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteEmployee(
            @PathVariable("id") String id) {

        boolean deleted = employeeService.deleteEmployee(id);

        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Employee " + id + " not found"));
        }

        return ResponseEntity.accepted().body(
                Map.of("message", "Employee " + id + " deleted"));
    }

    @DeleteMapping
    public ResponseEntity<Map<String, String>> deleteAllEmployees(
            @RequestParam(name = "confirm", required = false)
            String confirm) {

        boolean deleted = employeeService.deleteAllEmployees(confirm);

        if (!deleted) {
            return ResponseEntity.badRequest().body(
                    Map.of("message",
                            "Nothing deleted. Use ?confirm=true to delete all employees."));
        }

        return ResponseEntity.accepted().body(
                Map.of("message", "All employees deleted"));
    }
}
