package com.redstack.EmployeesApi.service;

import com.redstack.EmployeesApi.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class EmployeeServiceTest {
    private EmployeeService service;

    @BeforeEach
    void setUp() {
        service = new EmployeeService();
    }

    @Test
    void getAllEmployees_empty_returnsEmptyList() {
        assertTrue(service.getAllEmployees().isEmpty());
    }

    @Test
    void getEmployeeById_unknownId_returnsEmptyOptional() {
        assertTrue(service.getEmployeeById("missing").isEmpty());
    }

    @Test
    void createEmployee_newEmployee_returnsSameObject() {
        Employee employee = new Employee("E1", "Amina");

        assertSame(employee, service.createEmployee(employee));
    }

    @Test
    void updateEmployee_unknownId_returnsEmptyOptional() {
        assertTrue(service.updateEmployee("missing", new Employee(null, "Amina")).isEmpty());
    }

    @Test
    void deleteEmployee_unknownId_returnsEmptyOptional() {
        assertTrue(service.deleteEmployee("missing").isEmpty());
    }

    @Test
    void deleteAllEmployees_confirmationTrue_returnsTrue() {
        assertTrue(service.deleteAllEmployees("true"));
    }
}
