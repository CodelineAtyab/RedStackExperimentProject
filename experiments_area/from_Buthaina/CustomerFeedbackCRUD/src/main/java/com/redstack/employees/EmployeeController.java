
package com.redstack.employees;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.ArrayList;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private final List<Employee> employees = new ArrayList<>();

    // 1. Create employee
    @PostMapping
    public ResponseEntity<?> createEmployee(
            @RequestBody Employee employee) {

        if (employee.getId() == null ||
                employee.getId().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Employee ID is required");
        }

        if (employee.getName() == null ||
                employee.getName().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Employee name is required");
        }

        employees.add(employee);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(employee);
    }

    // 2. Get all employees
    @GetMapping
    public ResponseEntity<List<Employee>> getAllEmployees() {

        return ResponseEntity.ok(employees);
    }

    // 3. Get employee by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getEmployeeById(
            @PathVariable String id) {

        for (Employee employee : employees) {

            if (id.equals(employee.getId())) {

                return ResponseEntity.ok(employee);
            }
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Employee not found");
    }

    // 4. Update employee
    @PutMapping("/{id}")
    public ResponseEntity<?> updateEmployee(
            @PathVariable String id,
            @RequestBody Employee updatedEmployee) {

        if (updatedEmployee.getName() == null ||
                updatedEmployee.getName().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Employee name is required");
        }

        for (Employee employee : employees) {

            if (id.equals(employee.getId())) {

                employee.setName(updatedEmployee.getName());

                return ResponseEntity.ok(employee);
            }
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Employee not found");
    }

    // 5. Delete employee by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEmployee(
            @PathVariable String id) {

        for (Employee employee : employees) {

            if (id.equals(employee.getId())) {

                employees.remove(employee);

                return ResponseEntity.status(HttpStatus.ACCEPTED)
                        .body("Employee deleted successfully");
            }
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Employee not found");
    }

    // 6. Delete all employees
    @DeleteMapping
    public ResponseEntity<String> deleteAllEmployees(
            @RequestParam(required = false) String confirm) {

        if ("true".equals(confirm)) {

            employees.clear();

            return ResponseEntity.status(HttpStatus.ACCEPTED)
                    .body("All employees deleted successfully");
        }

        return ResponseEntity.badRequest()
                .body("Please provide confirm=true");
    }
}
