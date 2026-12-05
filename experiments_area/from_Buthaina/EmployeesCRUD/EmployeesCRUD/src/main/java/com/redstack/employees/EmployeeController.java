package com.redstack.employees;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.ArrayList;
@RestController
@RequestMapping("/employees")
public class EmployeeController {
    private List<Employee> employees = new ArrayList<>();
    @PostMapping
    public Employee createEmployee(@RequestBody Employee employee) {
        employees.add(employee);
        return employee;
    }
    @GetMapping
    public List<Employee> getAllEmployees() {
        return employees;
    }
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployeeById(@PathVariable String id) {
        for (Employee employee : employees) {
            if (employee.getId().equals(id)) {
                return ResponseEntity.ok(employee);
            }
        }
        return ResponseEntity.notFound().build();

    }
    @PutMapping("/{id}")
    public ResponseEntity<Employee> updateEmployee(
            @PathVariable String id,
            @RequestBody Employee updatedEmployee) {

        for (Employee employee : employees) {
            if (id.equals(employee.getId())) {
                employee.setName(updatedEmployee.getName());
                return ResponseEntity.ok(employee);
            }
        }

        return ResponseEntity.notFound().build();
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEmployee(@PathVariable String id) {

        for (Employee employee : employees) {
            if (id.equals(employee.getId())) {
                employees.remove(employee);
                return ResponseEntity.ok("Employee deleted successfully");
            }
        }

        return ResponseEntity.notFound().build();
    }
    @DeleteMapping
    public ResponseEntity<String> deleteAllEmployees(
            @RequestParam(required = false) String confirm) {

        if ("true".equals(confirm)) {
            employees.clear();
            return ResponseEntity.ok("All employees deleted successfully");
        }

        return ResponseEntity.badRequest()
                .body("Please provide confirm=true");
    }
    }

