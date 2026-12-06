package com.Employees.EmpAPI.Service;

import com.Employees.EmpAPI.Models.Employees;
import com.Employees.EmpAPI.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {
    private final EmployeeRepository employees;

    @Autowired
    public EmployeeService(EmployeeRepository employees) {
        this.employees = employees;
    }

    public List<Employees> findAll() {
        return employees.findAll();
    }

    public Employees findById(String id) {
        return employees.findById(id).orElse(null);
    }

    public Employees create(String name) {
        return employees.save(new Employees(null, name));
    }

    public Employees update(String id, String name) {
        Employees employee = findById(id);
        if (employee == null) {
            return null;
        }
        employee.setName(name);
        return employees.save(employee);
    }

    public boolean delete(String id) {
        Employees employee = findById(id);
        if (employee == null) {
            return false;
        }
        employees.delete(employee);
        return true;
    }

    public void deleteAll() {
        employees.deleteAllInBatch();
    }
}
