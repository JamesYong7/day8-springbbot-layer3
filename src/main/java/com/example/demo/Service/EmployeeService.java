package com.example.demo.Service;

import com.example.demo.Entity.Employee;
import com.example.demo.Exception.IllegalAgeException;
import com.example.demo.Exception.IllegalSalaryException;
import com.example.demo.Exception.IllegalStatusException;
import com.example.demo.Repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EmployeeService {
    private final EmployeeRepository employeeRepository;

    @Autowired
    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public List<Employee> getEmployees(@RequestParam(required = false) String gender, @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        return employeeRepository.getEmployees(gender, page, size);
    }

    public Employee createEmployee(@RequestBody Employee employee) {
        if(employee.getAge() == null){
            throw new IllegalAgeException("Age must not be null");
        }
        if (isInvalidAge(employee.getAge())) {
            throw new IllegalAgeException("Age must be between 18 and 65");
        }
        if(employee.getSalary() == null){
            throw new IllegalSalaryException("Salary must not be null");

        }
        if (!isValidSalaryWithLargerThen30Age(employee.getAge(), employee.getSalary())) {
            throw new IllegalSalaryException("Salary must be at least 20000 for employees older than 30");
        }
        employee.setStatus(true);
        return employeeRepository.createEmployee(employee);
    }

    public Employee getEmployeeById(@PathVariable int id) {
        Employee result =  employeeRepository.getEmployeeById(id);
        if (result == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found with id: " + id);
        }
        return result;
    }

    public Employee updateEmployee(@PathVariable int id, @RequestBody Employee updatedEmployee) {
        Employee found =  getEmployeeById(id);
        if (found == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found with id: " + id);
        }
        if(found.getStatus().equals(false)){
            throw new IllegalStatusException("Employee is already inactive");
        }
        return employeeRepository.updateEmployee(id, updatedEmployee);
    }

    public void deleteEmployee(@PathVariable int id) {
        Employee found =  getEmployeeById(id);
        if (found == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found with id: " + id);
        }
//        employeeRepository.deleteEmployee(id);
        if(found.getStatus().equals(false)){
            throw new IllegalStatusException("Employee is already inactive");
        }
        found.setStatus(false);
        employeeRepository.updateEmployee(id, found);
    }

    public boolean isInvalidAge(@PathVariable int age) {
        return age < 18 || age > 65;
    }

    public boolean isValidSalaryWithLargerThen30Age(@PathVariable int age, @PathVariable double salary) {
        return age <= 30 || !(salary < 20000);

    }

    public void clear(){
        employeeRepository.empty();
    }
}
