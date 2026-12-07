package com.example.employee_api.Service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.employee_api.Model.Employee;
import com.example.employee_api.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EmployeeServiceTest {
    private EmployeeRepository employeeRepository;
    private EmployeeService employeeService;

    @BeforeEach
    void setUp() {
        employeeRepository = mock(EmployeeRepository.class);
        employeeService = new EmployeeService(employeeRepository);
    }

    @Test
    void createEmployee_generatesIdAndSavesThroughRepository() {
        Employee employee = new Employee("client-provided-id", "Ayham");
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Employee created = employeeService.createEmployee(employee);

        assertSame(employee, created);
        assertTrue(created.getId() == null);
        verify(employeeRepository).save(employee);
    }

    @Test
    void deleteAllEmployees_withoutConfirmationDoesNotDelete() {
        assertTrue(employeeService.deleteAllEmployees(false).startsWith("Deletion cancelled"));
    }

    @Test
    void deleteAllEmployees_withConfirmationDeletesRepositoryRows() {
        employeeService.deleteAllEmployees(true);

        verify(employeeRepository).deleteAll();
    }
}
