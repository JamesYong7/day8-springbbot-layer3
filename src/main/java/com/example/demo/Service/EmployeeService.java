package com.example.demo.Service;

import com.example.demo.Entity.Employee;
import com.example.demo.Exception.IllegalAgeException;
import com.example.demo.Exception.IllegalSalaryException;
import com.example.demo.Exception.IllegalStatusException;
import com.example.demo.Repository.IEmploymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {
    private final IEmploymentRepository employeeRepository;

    @Autowired
    public EmployeeService(IEmploymentRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public List<Employee> getEmployees(@RequestParam(required = false) String gender, @RequestParam(required = false) Integer page, @RequestParam(required = false) Integer size) {
        if(gender == null){
            if (page == null || size == null) {
                return employeeRepository.findAll();
            }else {
                Pageable pageable = PageRequest.of(page - 1, size);
                return employeeRepository.findAll(pageable).stream().toList();
            }
        }else {
            if (page == null || size == null) {
                return employeeRepository.findByGender(gender);
            }
            Pageable pageable = PageRequest.of(page - 1, size);
            return employeeRepository.findByGender(gender, pageable).stream().toList();
        }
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
        return employeeRepository.save(employee);
    }

    public Employee getEmployeeById(@PathVariable int id) {
        Optional<Employee> result =  employeeRepository.findById(id);
        if (result.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found with id: " + id);
        }
        return result.orElse(null);
    }

    public Employee updateEmployee(@PathVariable int id, @RequestBody Employee updatedEmployee) {
        Employee found =  getEmployeeById(id);
        if (found == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found with id: " + id);
        }
        if(found.getStatus().equals(false)){
            throw new IllegalStatusException("Employee is already inactive");
        }
        updatedEmployee.setId(id);
        return employeeRepository.save(updatedEmployee);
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
        employeeRepository.save(found);
    }

    public boolean isInvalidAge(@PathVariable int age) {
        return age < 18 || age > 65;
    }

    public boolean isValidSalaryWithLargerThen30Age(@PathVariable int age, @PathVariable double salary) {
        return age <= 30 || !(salary < 20000);

    }

    public void clear(){
        employeeRepository.deleteAll();
    }
}
