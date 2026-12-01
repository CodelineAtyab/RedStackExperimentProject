package com.noor.employeesapi.service;

import com.noor.employeesapi.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class EmployeeServiceTest {






    private EmployeeService employeeService;

    @BeforeEach
    void setUp() {
        employeeService = new EmployeeService();
    }

    @Test
    void getAllEmployees_emptyList_returnsEmptyList() {
        assertTrue(employeeService.getAllEmployees().isEmpty());
    }

    @Test
    void addEmployee_newEmployee_addsEmployee() {
        Employee employee = new Employee(1, "Ali", "IT");
        employeeService.addEmployee(employee);

        assertEquals(1, employeeService.getAllEmployees().size());
    }

    @Test
    void getEmployeeById_existingId_returnsEmployee() {
        Employee employee = new Employee(1, "Ali", "IT");
        employeeService.addEmployee(employee);

        assertSame(employee, employeeService.getEmployeeById(1));
    }

    @Test
    void getEmployeeById_unknownId_returnsNull() {
        assertEquals(null, employeeService.getEmployeeById(99));
    }

    @Test
    void updateEmployee_existingId_updatesEmployee() {
        Employee employee = new Employee(1, "Ali", "IT");
        employeeService.addEmployee(employee);

        Employee updated = new Employee(1, "Ahmed", "HR");
        Employee result = employeeService.updateEmployee(1, updated);

        assertNotNull(result);
        assertEquals("Ahmed", result.getName());
        assertEquals("HR", result.getDepartment());
    }

    @Test
    void deleteEmployee_existingId_deletesEmployee() {
        Employee employee = new Employee(1, "Ali", "IT");
        employeeService.addEmployee(employee);

        assertEquals("Employee deleted successfully",
                employeeService.deleteEmployee(1));

        assertTrue(employeeService.getAllEmployees().isEmpty());
    }

    @Test
    void deleteAllEmployees_existingEmployees_returnsEmptyList() {
        Employee employee = new Employee(1, "Ali", "IT");
        employeeService.addEmployee(employee);

        employeeService.deleteAllEmployees();

        assertTrue(employeeService.getAllEmployees().isEmpty());
    }

    @Test
    void addEmployee_duplicateId_returnsNull() {
        Employee employee = new Employee(1, "Ali", "IT");
        employeeService.addEmployee(employee);

        Employee duplicate = new Employee(1, "Ahmed", "HR");

        assertEquals(null, employeeService.addEmployee(duplicate));
    }
}