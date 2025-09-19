package com.example.pfe2.service;

import com.example.pfe2.entity.Employee;
import com.example.pfe2.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {
    private final UserService userService;
    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository, UserService userService) {
        this.employeeRepository = employeeRepository;
        this.userService = userService;
    }
    public Employee save(Employee employee) {
        return employeeRepository.save(employee);
    }
    public Employee addEmployee(Employee employee, String password) {
        Employee savedEmployee = employeeRepository.save(employee);
        userService.createUserFromEmployee(savedEmployee, password);
        return savedEmployee;
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employé non trouvé"));
    }

    public void deleteEmployee(Long id) {
        employeeRepository.deleteById(id);
    }

    public Employee updateEmployee(Employee employee) {
        return employeeRepository.save(employee);
    }
}
