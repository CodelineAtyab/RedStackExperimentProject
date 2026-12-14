package com.example.employee_api.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.employee_api.Model.Employee;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EmployeeServiceTest {
    private EmployeeService employeeService;

    @BeforeEach
    void setUp() {
        employeeService = new EmployeeService();
    }

    // ---------- CREATE ----------

    @Test
    void createEmployee_employee_addsAndReturnsEmployee() {
        Employee employee = employee("employee-1", "Ayham");

        assertSame(employee, employeeService.createEmployee(employee));
        assertSame(employee, employeeService.getAllEmployees().get(0));
    }

    // ---------- READ ----------

    @Test
    void getAllEmployees_emptyService_returnsEmptyList() {
        assertTrue(employeeService.getAllEmployees().isEmpty());
    }

    @Test
    void getEmployeeById_existingId_returnsEmployee() {
        Employee employee = employee("employee-1", "Ayham");
        employeeService.createEmployee(employee);

        assertEquals(Optional.of(employee), employeeService.getEmployeeById("employee-1"));
    }

    @Test
    void getEmployeeById_unknownId_returnsEmpty() {
        assertEquals(Optional.empty(), employeeService.getEmployeeById("unknown"));
    }

    // ---------- UPDATE ----------

    @Test
    void updateEmployee_existingId_replacesEmployeeAndKeepsId() {
        employeeService.createEmployee(employee("employee-1", "Ayham"));
        Employee updated = employee("different-id", "Ahmed");

        assertEquals(Optional.of(updated), employeeService.updateEmployee("employee-1", updated));
        assertEquals("employee-1", updated.getId());
        assertEquals("Ahmed", employeeService.getEmployeeById("employee-1").get().getName());
    }

    @Test
    void updateEmployee_unknownId_returnsEmpty() {
        assertEquals(Optional.empty(), employeeService.updateEmployee("unknown", employee("unknown", "Ahmed")));
    }

    // ---------- DELETE ----------

    @Test
    void deleteEmployee_existingId_returnsAndRemovesEmployee() {
        Employee employee = employee("employee-1", "Ayham");
        employeeService.createEmployee(employee);

        assertEquals(Optional.of(employee), employeeService.deleteEmployee("employee-1"));
        assertTrue(employeeService.getAllEmployees().isEmpty());
    }

    @Test
    void deleteEmployee_unknownId_returnsEmpty() {
        assertEquals(Optional.empty(), employeeService.deleteEmployee("unknown"));
    }

    @Test
    void deleteAllEmployees_withoutConfirmation_keepsEmployees() {
        Employee employee = employee("employee-1", "Ayham");
        employeeService.createEmployee(employee);

        assertEquals("Deletion cancelled. Send confirm=true to delete all employees.",
                employeeService.deleteAllEmployees(false));
        assertSame(employee, employeeService.getAllEmployees().get(0));
    }

    @Test
    void deleteAllEmployees_withConfirmation_clearsEmployees() {
        employeeService.createEmployee(employee("employee-1", "Ayham"));

        assertEquals("All employees deleted successfully.", employeeService.deleteAllEmployees(true));
        assertTrue(employeeService.getAllEmployees().isEmpty());
    }

    private static Employee employee(String id, String name) {
        return new Employee(id, name);
    }
}
