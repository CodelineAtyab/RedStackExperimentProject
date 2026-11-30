package com.redstack.employeeApi.services;

import com.redstack.employeeApi.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class EmployeeServiceTest {
    private EmployeeService employeeService ;
    @BeforeEach
    public void setUp() {
        employeeService = new EmployeeService();
    }
    //Create
    @Test
    void addEmployee_validEmployee_addsEmployee() {
        Employee employee = new Employee();
        employee.setId(1);
        employee.setName("sara");
        employeeService.addEmployee(employee);
        assertEquals(1, employeeService.getEmployees().size()); //checks that the employees list contains exactly one employee.
    }

    //Read
    @Test
    void getEmployees_validEmployee_returnsEmployees() {
        assertTrue(employeeService.getEmployees().isEmpty());
    }

    @Test
    void getEmployee_existingId_returnsEmployee() {

        Employee employee = new Employee();
        employee.setId(1);
        employee.setName("sara");

        employeeService.addEmployee(employee);

        Employee result = employeeService.getEmployee(1);

        assertNotNull(result);
        assertSame(employee, result);
    }

    @Test
    void getEmployee_unknownId_returnsNull() {

        Employee result = employeeService.getEmployee(99);

        assertNull(result);
    }

    //update
    @Test
    void updateEmployee_existingId_updatesName() {
        Employee employee = new Employee();
        employee.setId(1);
        employee.setName("Sara");
        employeeService.addEmployee(employee);

        Employee updated = new Employee();
        updated.setId(1);
        updated.setName("Reham");

        Employee result = employeeService.updateEmployee(1, updated);

        assertEquals("Reham", result.getName());
    }

    @Test
    void updateEmployee_unknownId_returnsNull() {
        Employee updated = new Employee();
        updated.setId(99);
        updated.setName("Reham");

        assertNull(employeeService.updateEmployee(99, updated));
    }
    //delete
    @Test
    void deleteEmployee_existingId_removesEmployee() {
        Employee employee = new Employee();
        employee.setId(1);
        employeeService.addEmployee(employee);

        employeeService.deleteEmployee(1);

        assertTrue(employeeService.getEmployees().isEmpty());
    }

    @Test
    void deleteEmployee_unknownId_returnsNull() {
        assertNull(employeeService.deleteEmployee(99));
    }

    // DELETE ALL
    @Test
    void deleteAllEmployees_removesAllEmployees() {
        Employee employee = new Employee();
        employee.setId(1);
        employeeService.addEmployee(employee);

        employeeService.deleteAllEmployees();

        assertEquals(0, employeeService.getEmployees().size());
    }

}