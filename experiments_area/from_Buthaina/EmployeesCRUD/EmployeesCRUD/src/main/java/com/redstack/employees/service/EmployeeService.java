package com.redstack.employees.service;
import com.redstack.employees.Employee;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class EmployeeService {

    public boolean deleteEmployee(String id) {
        for (Employee employee : employees) {
            if (id.equals(employee.getId())) {
                employees.remove(employee);
                return true;
            }
        }

        return false;
    }

    public Employee updateEmployee(String id, Employee updatedEmployee) {

        for (Employee employee : employees) {
            if (id.equals(employee.getId())) {
                employee.setName(updatedEmployee.getName());
                return employee;
            }
        }

        return null;
    }

    public Employee getEmployeeById(String id) {
        for (Employee employee : employees) {
            if (employee.getId().equals(id)) {
                return employee;
            }
        }
        return null;
    }

    private List<Employee> employees = new ArrayList<>();

    public Employee createEmployee(Employee employee) {
        employees.add(employee);
        return employee;
    }

    public List<Employee> getAllEmployees() {
        return employees;
    }

    public boolean deleteAllEmployees(String confirm) {

        if ("true".equals(confirm)) {
            employees.clear();
            return true;
        }

        return false;
    }
}