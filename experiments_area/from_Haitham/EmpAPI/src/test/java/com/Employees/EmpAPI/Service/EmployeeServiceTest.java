package com.Employees.EmpAPI.Service;

import com.Employees.EmpAPI.Controller.EmployeeController.Employees;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeServiceTest {
    private EmployeeService service;

    @BeforeEach
    void setUp() {
        service = new EmployeeService();
    }

    // ---------- CREATE ----------
    @Test
    void newFeedbackk_validEmployee_addsToList() {
        Employees employee = new Employees("1", "Haitham");
        Employees saved = service.newFeedbackk(employee);
        assertSame(employee, saved);
        assertEquals(List.of(employee), service.getAllEmp());
    }

    // ---------- READ ----------
    @Test
    void getAllEmp_freshService_returnsEmptyList() {
        assertTrue(service.getAllEmp().isEmpty());
    }

    @Test
    void getAllEmp_twoEmployees_returnsBoth() {
        Employees first = new Employees("1", "Ali");
        Employees second = new Employees("2", "Omar");
        service.newFeedbackk(first);
        service.newFeedbackk(second);
        assertEquals(List.of(first, second), service.getAllEmp());
    }

    @Test
    void getSpecificId_existingId_returnsEmployee() {
        Employees employee = new Employees("1", "Ali");
        service.newFeedbackk(employee);
        assertSame(employee, service.getSpecificId("1"));
    }

    @Test
    void getSpecificId_unknownId_returnsNull() {
        service.newFeedbackk(new Employees("1", "Ali"));
        assertNull(service.getSpecificId("99"));
    }

    // ---------- UPDATE ----------
    @Test
    void updatee_existingId_updatesNameAndKeepsId() {
        service.newFeedbackk(new Employees("1", "Old"));
        Employees updated = service.updatee("1", new Employees("2", "New"));
        assertNotNull(updated);
        assertEquals("1", updated.id());
        assertEquals("New", updated.name());
        assertSame(updated, service.getSpecificId("1"));
    }

    @Test
    void updatee_unknownId_returnsNull() {
        assertNull(service.updatee("99", new Employees("99", "New")));
    }

    // ---------- DELETE ----------
    @Test
    void deletee_existingId_removesEmployee() {
        service.newFeedbackk(new Employees("1", "Ali"));
        assertTrue(service.deletee("1"));
        assertTrue(service.getAllEmp().isEmpty());
    }

    @Test
    void deletee_unknownId_returnsFalse() {
        assertFalse(service.deletee("99"));
    }

    @Test
    void deleteAlll_confirmed_clearsList() {
        service.newFeedbackk(new Employees("1", "Ali"));
        assertTrue(service.deleteAlll(true));
        assertTrue(service.getAllEmp().isEmpty());
    }

    @Test
    void deleteAlll_falseConfirmation_keepsList() {
        Employees employee = new Employees("1", "Ali");
        service.newFeedbackk(employee);
        assertFalse(service.deleteAlll(false));
        assertEquals(List.of(employee), service.getAllEmp());
    }

    @Test
    void deleteAlll_missingConfirmation_keepsList() {
        Employees employee = new Employees("1", "Ali");
        service.newFeedbackk(employee);
        assertFalse(service.deleteAlll(null));
        assertEquals(List.of(employee), service.getAllEmp());
    }
}
