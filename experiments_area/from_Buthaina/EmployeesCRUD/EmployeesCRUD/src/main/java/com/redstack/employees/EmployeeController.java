package com.redstack.employees;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.redstack.employees.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;
@RestController
@RequestMapping("/employees")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @PostMapping
    public ResponseEntity<Employee> createEmployee(@RequestBody Employee employee) {

        Employee createdEmployee = employeeService.createEmployee(employee);

        return ResponseEntity.status(201).body(createdEmployee);
    }

    @GetMapping
    public ResponseEntity<List<Employee>> getAllEmployees() {
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getEmployeeById(@PathVariable String id) {

        Employee employee = employeeService.getEmployeeById(id);

        if (employee != null) {
            return ResponseEntity.ok(employee);
        }

        return ResponseEntity.status(404)
                .body("Employee " + id + " not found");
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateEmployee(
            @PathVariable String id,
            @RequestBody Employee updatedEmployee) {

        Employee employee = employeeService.updateEmployee(id, updatedEmployee);

        if (employee != null) {
            return ResponseEntity.ok(employee);
        }

        return ResponseEntity.status(404)
                .body("Employee " + id + " not found");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAllEmployees(
            @RequestParam(required = false) String confirm) {

        boolean deleted = employeeService.deleteAllEmployees(confirm);

        if (deleted) {
            return ResponseEntity.ok("All employees deleted successfully");
        }

        return ResponseEntity.badRequest()
                .body("Please provide confirm=true");
    }
}