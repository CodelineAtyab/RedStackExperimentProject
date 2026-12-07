package com.redstack.employees.service;
import com.redstack.employees.Employee;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.http.ResponseEntity;

@Service
public class EmployeeService {
    public ResponseEntity<String> deleteEmployee(String id) {

        for (Employee employee : employees) {
            if (id.equals(employee.getId())) {
                employees.remove(employee);
                return ResponseEntity.ok("Employee deleted successfully");
            }
        }

        return ResponseEntity.notFound().build();
    }
    public ResponseEntity<Employee> updateEmployee(
            String id, Employee updatedEmployee) {

        for (Employee employee : employees) {
            if (id.equals(employee.getId())) {
                employee.setName(updatedEmployee.getName());
                return ResponseEntity.ok(employee);
            }
        }

        return ResponseEntity.notFound().build();
    }
    public ResponseEntity<Employee> getEmployeeById(String id) {
        for (Employee employee : employees) {
            if (employee.getId().equals(id)) {
                return ResponseEntity.ok(employee);
            }
        }
        return ResponseEntity.notFound().build();
    }
    private List<Employee> employees = new ArrayList<>();
    public Employee createEmployee(Employee employee) {
        employees.add(employee);
        return employee;
    }
    public List<Employee> getAllEmployees() {
        return employees;
    }
    public ResponseEntity<String> deleteAllEmployees(String confirm) {
        if ("true".equals(confirm)) {
            employees.clear();
            return ResponseEntity.ok("All employees deleted successfully");
        }

        return ResponseEntity.badRequest()
                .body("Please provide confirm=true");
    }

}