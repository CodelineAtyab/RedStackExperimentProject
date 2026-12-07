package com.noor.employeesapi.service;

import com.noor.employeesapi.model.Employee;
import com.noor.employeesapi.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void getAllEmployees_emptyList_returnsEmptyList() {
        when(employeeRepository.findAll()).thenReturn(List.of());

        assertTrue(employeeService.getAllEmployees().isEmpty());
    }

    @Test
    void addEmployee_newEmployee_addsEmployee() {
        Employee employee = new Employee("Ali", "IT");

        when(employeeRepository.save(employee)).thenReturn(employee);

        assertSame(employee, employeeService.addEmployee(employee));

        verify(employeeRepository).save(employee);
    }

    @Test
    void getEmployeeById_existingId_returnsEmployee() {
        Employee employee = new Employee("Ali", "IT");
        employee.setId("1");

        when(employeeRepository.findById("1"))
                .thenReturn(Optional.of(employee));

        assertSame(employee, employeeService.getEmployeeById("1"));
    }

    @Test
    void getEmployeeById_unknownId_returnsNull() {
        when(employeeRepository.findById("99"))
                .thenReturn(Optional.empty());

        assertNull(employeeService.getEmployeeById("99"));
    }

    @Test
    void updateEmployee_existingId_updatesEmployee() {
        Employee employee = new Employee("Ali", "IT");
        employee.setId("1");

        Employee updated = new Employee("Ahmed", "HR");

        when(employeeRepository.findById("1"))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.save(employee))
                .thenReturn(employee);

        Employee result = employeeService.updateEmployee("1", updated);

        assertNotNull(result);
        assertEquals("Ahmed", result.getName());
        assertEquals("HR", result.getDepartment());

        verify(employeeRepository).save(employee);
    }

    @Test
    void deleteEmployee_existingId_deletesEmployee() {
        when(employeeRepository.existsById("1")).thenReturn(true);

        assertEquals("Employee deleted successfully",
                employeeService.deleteEmployee("1"));

        verify(employeeRepository).deleteById("1");
    }

    @Test
    void deleteAllEmployees_callsRepositoryDeleteAll() {
        assertEquals("All employees deleted successfully",
                employeeService.deleteAllEmployees());

        verify(employeeRepository).deleteAll();
    }

    @Test
    void addEmployee_withId_clearsIdBeforeSaving() {
        Employee employee = new Employee("Ahmed", "HR");
        employee.setId("1");

        when(employeeRepository.save(employee)).thenReturn(employee);

        employeeService.addEmployee(employee);

        assertNull(employee.getId());

        verify(employeeRepository).save(employee);
    }
}