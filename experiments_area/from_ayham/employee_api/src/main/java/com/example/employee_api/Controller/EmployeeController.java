// .\mvnw.cmd spring-boot:run
//
// GET http://localhost:8080/employees
// POST http://localhost:8080/employees {"id":"emp-1","name":"Alex"}
// GET http://localhost:8080/employees/emp-1
// PUT http://localhost:8080/employees/emp-1
// DELETE http://localhost:8080/employees/emp-1
// DELETE http://localhost:8080/employees?confirm=true

// http://localhost:8081/employees 
package com.example.employee_api.Controller;

import java.util.List;
import java.util.Optional;

import com.example.employee_api.Model.Employee;
import com.example.employee_api.Service.EmployeeService;
import com.example.employee_api.dto.EmployeeRequest;
import com.example.employee_api.dto.EmployeeResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/employees")
public class EmployeeController {
    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public ResponseEntity<List<Employee>> getAllEmployees() {
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getEmployeeById(@PathVariable String id) {
        Optional<Employee> employee = employeeService.getEmployeeById(id);
        if (employee.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Employee with ID " + id + " not found.");
        }

        return ResponseEntity.ok(employee.get());
    }

    @PostMapping
    public ResponseEntity<?> createEmployee(@RequestBody(required = false) EmployeeRequest employeeRequest) {
        if (employeeRequest == null || employeeRequest.name == null || employeeRequest.name.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Employee name is required.");
        }

        Employee employee = employeeService.createEmployee(new Employee(null, employeeRequest.name));
        EmployeeResponse employeeResponse = new EmployeeResponse(employee.getName(), employee.getId());
        employeeResponse.setMessage("Employee Created");
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeResponse);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateEmployee(
            @PathVariable String id,
            @RequestBody(required = false) Employee updatedEmployee) {
        if (employeeService.getEmployeeById(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Employee with ID " + id + " not found.");
        }
        if (updatedEmployee == null || updatedEmployee.getName() == null || updatedEmployee.getName().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Employee name is required.");
        }

        Optional<Employee> employee = employeeService.updateEmployee(id, updatedEmployee);
        if (employee.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Employee with ID " + id + " not found.");
        }

        return ResponseEntity.ok(employee.get());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEmployee(@PathVariable String id) {
        Optional<Employee> employee = employeeService.deleteEmployee(id);
        if (employee.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Employee with ID " + id + " not found.");
        }

        String message = "Employee with ID " + employee.get().getId() + " deleted successfully.";
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(message);
    }

    @DeleteMapping
    public ResponseEntity<String> deleteAllEmployees(
            @RequestParam(required = false, defaultValue = "false") boolean confirm) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(employeeService.deleteAllEmployees(confirm));
    }
}
