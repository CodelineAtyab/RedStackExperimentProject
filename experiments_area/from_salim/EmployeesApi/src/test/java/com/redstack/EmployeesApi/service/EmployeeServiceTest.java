package com.redstack.EmployeesApi.service;

import com.redstack.EmployeesApi.model.Employee;
import com.redstack.EmployeesApi.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmployeeServiceTest {
    private EmployeeRepository employeeRepository;
    private EmployeeService service;

    @BeforeEach
    void setUp() {
        employeeRepository = mock(EmployeeRepository.class);
        service = new EmployeeService(employeeRepository);
    }

    @Test
    void getAllEmployees_empty_returnsEmptyList() {
        when(employeeRepository.findAll()).thenReturn(List.of());

        assertTrue(service.getAllEmployees().isEmpty());
    }

    @Test
    void getEmployeeById_unknownId_returnsEmptyOptional() {
        when(employeeRepository.findById("missing"))
                .thenReturn(Optional.empty());

        assertTrue(service.getEmployeeById("missing").isEmpty());
    }

    @Test
    void createEmployee_newEmployee_savesAndReturnsIt() {
        Employee employee = new Employee("Amina");
        when(employeeRepository.save(employee)).thenReturn(employee);

        Employee result = service.createEmployee(employee);

        assertSame(employee, result);
        verify(employeeRepository).save(employee);
    }

    @Test
    void updateEmployee_unknownId_returnsEmptyOptional() {
        when(employeeRepository.findById("missing"))
                .thenReturn(Optional.empty());

        assertTrue(
                service.updateEmployee("missing", new Employee("Amina")).isEmpty()
        );
    }

    @Test
    void deleteEmployee_unknownId_returnsEmptyOptional() {
        when(employeeRepository.findById("missing"))
                .thenReturn(Optional.empty());

        assertTrue(service.deleteEmployee("missing").isEmpty());
        verify(employeeRepository, never()).delete(any(Employee.class));
    }

    @Test
    void deleteAllEmployees_confirmationTrue_returnsTrue() {
        assertTrue(service.deleteAllEmployees("true"));
        verify(employeeRepository).deleteAll();
    }
}