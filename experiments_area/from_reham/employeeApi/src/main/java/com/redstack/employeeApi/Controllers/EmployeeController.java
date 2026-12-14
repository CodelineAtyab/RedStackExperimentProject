package com.redstack.employeeApi.Controllers;


import java.util.List;
import com.redstack.employeeApi.Employee;
import com.redstack.employeeApi.services.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    // POST - Add employee
    @PostMapping
    public ResponseEntity<?> addEmployee(@RequestBody Employee employee) {
        if (employee.getName() == null || employee.getName().isBlank()) {
            return ResponseEntity.badRequest().body("Employee name is required");
        }

        return new ResponseEntity<>(
                employeeService.addEmployee(employee),
                HttpStatus.CREATED
        );
    }
    @GetMapping
    public ResponseEntity<List<Employee>> getEmployees() {
        return ResponseEntity.ok(employeeService.getEmployees());
    }
    // 3. GET one employee by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getEmployee(@PathVariable int id) {

        Employee employee = employeeService.getEmployee(id);

        if (employee == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Employee not found");
        }

        return ResponseEntity.ok(employee);
    }

    // 4. PUT - Update employee
    @PutMapping("/{id}")
    public ResponseEntity<?> updateEmployee(
            @PathVariable int id,
            @RequestBody Employee updatedEmployee) {

        if (updatedEmployee.getId() != id) {
            return ResponseEntity.badRequest()
                    .body("Employee ID must match the URL ID");
        }

        Employee employee = employeeService.updateEmployee(id, updatedEmployee);

        if (employee == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Employee not found");
        }

        return ResponseEntity.ok(employee);
    }

    // 5. DELETE one employee
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEmployee(@PathVariable int id) {

        Employee employee = employeeService.deleteEmployee(id);

        if (employee == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Employee not found");
        }

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(
                "Employee " + employee.getName() + " deleted successfully"
        );
    }



    // 6. DELETE all employees
    @DeleteMapping
    public ResponseEntity<String> deleteAllEmployees(
            @RequestParam(required = false) String confirm) {

        if (!"true".equals(confirm)) {
            return ResponseEntity.badRequest()
                    .body("Please provide confirm=true to delete all employees");
        }

        employeeService.deleteAllEmployees();

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body("All employees deleted successfully");    }
}






