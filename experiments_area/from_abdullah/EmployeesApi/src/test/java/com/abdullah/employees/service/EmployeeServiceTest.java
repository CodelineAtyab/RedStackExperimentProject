package com.abdullah.employees.service;

import com.abdullah.employees.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeServiceTest {

    private EmployeeService employeeService;

    @BeforeEach
    void setUp() {
        employeeService = new EmployeeService();
    }

    @Test
    void addEmployee_validEmployee_returnsSameEmployee() {
        Employee employee = employee("e1", "Sara");

        Employee created = employeeService.addEmployee(employee);

        assertSame(employee, created);
    }

    @Test
    void getAllEmployees_twoEmployees_returnsBoth() {
        Employee sara = employeeService.addEmployee(employee("e1", "Sara"));
        Employee ali = employeeService.addEmployee(employee("e2", "Ali"));

        assertEquals(List.of(sara, ali), employeeService.getAllEmployees());
    }

    @Test
    void getEmployee_knownId_returnsMatchingEmployee() {
        Employee employee = employeeService.addEmployee(employee("e1", "Sara"));

        assertSame(employee, employeeService.getEmployee("e1"));
    }

    @Test
    void getEmployee_unknownId_returnsNull() {
        assertNull(employeeService.getEmployee("missing"));
    }

    @Test
    void updateEmployee_knownId_updatesNameAndKeepsId() {
        employeeService.addEmployee(employee("e1", "Sara"));

        Employee updated = employeeService.updateEmployee("e1", employee("e2", "Sarah"));

        assertEquals("Sarah", updated.getName());
        assertEquals("e1", updated.getId());
    }

    @Test
    void deleteEmployee_knownId_removesEmployee() {
        employeeService.addEmployee(employee("e1", "Sara"));

        boolean removed = employeeService.deleteEmployee("e1");

        assertTrue(removed);
        assertNull(employeeService.getEmployee("e1"));
    }

    @Test
    void deleteAllEmployees_confirmed_clearsStore() {
        employeeService.addEmployee(employee("e1", "Sara"));

        boolean removed = employeeService.deleteAllEmployees("true");

        assertTrue(removed);
        assertTrue(employeeService.getAllEmployees().isEmpty());
    }

    @Test
    void deleteAllEmployees_notConfirmed_keepsStore() {
        Employee employee = employeeService.addEmployee(employee("e1", "Sara"));

        boolean removed = employeeService.deleteAllEmployees("false");

        assertFalse(removed);
        assertEquals(List.of(employee), employeeService.getAllEmployees());
    }

    private Employee employee(String id, String name) {
        Employee employee = new Employee();
        employee.setId(id);
        employee.setName(name);
        return employee;
    }
}
