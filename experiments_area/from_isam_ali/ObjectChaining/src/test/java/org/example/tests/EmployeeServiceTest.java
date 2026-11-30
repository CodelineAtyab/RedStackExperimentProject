package org.example.tests;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;

import org.example.Employee;
import org.example.services.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EmployeeServiceTest {

    private EmployeeService employeeService;

    @BeforeEach
    void setUp() {
        employeeService = new EmployeeService();   // fresh, empty service, no Spring
    }

    // ---------- CREATE ----------

    @Test
    void create_newEmployee_addsToList() {
        employeeService.create(new Employee("e1", "Ali", "Developer"));

        assertEquals(1, employeeService.getAll().size());
    }

    @Test
    void create_newEmployee_returnsSameObject() {
        Employee employee = new Employee("e1", "Ali", "Developer");

        Employee result = employeeService.create(employee);

        assertSame(employee, result);
    }

    // ---------- READ ALL ----------

    @Test
    void getAll_noEmployees_returnsEmptyList() {
        assertTrue(employeeService.getAll().isEmpty());
    }

    @Test
    void getAll_twoEmployeesCreated_returnsBoth() {
        employeeService.create(new Employee("e1", "Ali", "Developer"));
        employeeService.create(new Employee("e2", "Mona", "Tester"));

        assertEquals(2, employeeService.getAll().size());
    }

    // ---------- READ ONE ----------

    @Test
    void getOne_existingId_returnsEmployee() {
        Employee employee = employeeService.create(new Employee("e1", "Ali", "Developer"));

        Optional<Employee> result = employeeService.getOne("e1");

        assertTrue(result.isPresent());
        assertSame(employee, result.get());
    }

    @Test
    void getOne_unknownId_returnsEmpty() {
        employeeService.create(new Employee("e1", "Ali", "Developer"));

        assertTrue(employeeService.getOne("99").isEmpty());
    }

    // ---------- UPDATE ----------

    @Test
    void update_existingId_replacesNameAndRole() {
        employeeService.create(new Employee("e1", "Ali", "Developer"));

        Optional<Employee> result = employeeService.update("e1", new Employee(null, "Ali Said", "Lead"));

        assertTrue(result.isPresent());
        assertEquals("e1", result.get().getId());
        assertEquals("Ali Said", result.get().getName());
        assertEquals("Lead", result.get().getRole());
    }

    @Test
    void update_idInBodyIsDifferent_keepsTheOriginalId() {
        employeeService.create(new Employee("e1", "Ali", "Developer"));

        Optional<Employee> result = employeeService.update("e1", new Employee("other", "Ali", "Lead"));

        assertEquals("e1", result.get().getId());
    }

    @Test
    void update_existingId_listSizeStaysTheSame() {
        employeeService.create(new Employee("e1", "Ali", "Developer"));

        employeeService.update("e1", new Employee(null, "Ali Said", "Lead"));

        assertEquals(1, employeeService.getAll().size());
    }

    @Test
    void update_unknownId_returnsEmpty() {
        employeeService.create(new Employee("e1", "Ali", "Developer"));

        Optional<Employee> result = employeeService.update("99", new Employee(null, "X", "Y"));

        assertTrue(result.isEmpty());
    }

    @Test
    void update_unknownId_doesNotChangeExistingEmployee() {
        employeeService.create(new Employee("e1", "Ali", "Developer"));

        employeeService.update("99", new Employee(null, "X", "Y"));

        assertEquals("Ali", employeeService.getOne("e1").get().getName());
    }

    // ---------- DELETE ----------

    @Test
    void deleteOne_existingId_returnsTrueAndRemoves() {
        employeeService.create(new Employee("e1", "Ali", "Developer"));

        boolean deleted = employeeService.deleteOne("e1");

        assertTrue(deleted);
        assertTrue(employeeService.getAll().isEmpty());
    }

    @Test
    void deleteOne_unknownId_returnsFalse() {
        employeeService.create(new Employee("e1", "Ali", "Developer"));

        boolean deleted = employeeService.deleteOne("99");

        assertFalse(deleted);
        assertEquals(1, employeeService.getAll().size());
    }

    @Test
    void deleteAll_withEmployees_emptiesTheList() {
        employeeService.create(new Employee("e1", "Ali", "Developer"));
        employeeService.create(new Employee("e2", "Mona", "Tester"));

        employeeService.deleteAll();

        assertTrue(employeeService.getAll().isEmpty());
    }
}