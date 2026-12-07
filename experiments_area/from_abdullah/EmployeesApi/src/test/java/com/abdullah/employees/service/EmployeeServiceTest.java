package com.abdullah.employees.service;

import com.abdullah.employees.Employee;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = {"spring.jpa.hibernate.ddl-auto=create-drop", "spring.jpa.show-sql=false"})
@Import({EmployeeService.class})
class EmployeeServiceTest {

    @Autowired
    private EmployeeService employees;

    @Test
    void addEmployee_assignsUuid() {
        Employee saved = employees.addEmployee(employee("Sara"));
        assertEquals(saved.getId(), UUID.fromString(saved.getId()).toString());
    }

    @Test
    void getAllEmployees_returnsBoth() {
        employees.addEmployee(employee("Sara"));
        employees.addEmployee(employee("Ali"));
        assertEquals(2, employees.getAllEmployees().size());
    }

    @Test
    void getEmployee_knownId_returnsEmployee() {
        Employee saved = employees.addEmployee(employee("Sara"));
        assertEquals("Sara", employees.getEmployee(saved.getId()).getName());
    }

    @Test
    void getEmployee_unknownId_returnsNull() {
        assertNull(employees.getEmployee("missing"));
    }

    @Test
    void updateEmployee_keepsIdAndChangesName() {
        Employee saved = employees.addEmployee(employee("Sara"));
        Employee updated = employees.updateEmployee(saved.getId(), employee("Salma"));
        assertEquals(saved.getId(), updated.getId());
        assertEquals("Salma", employees.getEmployee(saved.getId()).getName());
    }

    @Test
    void deleteEmployee_removesEmployee() {
        Employee saved = employees.addEmployee(employee("Sara"));
        assertTrue(employees.deleteEmployee(saved.getId()));
        assertNull(employees.getEmployee(saved.getId()));
    }

    @Test
    void deleteAllEmployees_confirmed_clearsStore() {
        employees.addEmployee(employee("Sara"));
        assertTrue(employees.deleteAllEmployees("true"));
        assertTrue(employees.getAllEmployees().isEmpty());
    }

    @Test
    void deleteAllEmployees_notConfirmed_keepsStore() {
        Employee saved = employees.addEmployee(employee("Sara"));
        assertFalse(employees.deleteAllEmployees("false"));
        assertEquals(saved.getId(), employees.getAllEmployees().get(0).getId());
    }

    private Employee employee(String name) {
        Employee employee = new Employee();
        employee.setName(name);
        return employee;
    }
}
