package com.example.demo;

import com.example.demo.Entity.Employee;
import com.example.demo.Exception.IllegalAgeException;
import com.example.demo.Exception.IllegalSalaryException;
import com.example.demo.Repository.EmployeeRepository;
import com.example.demo.Service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTest {
    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void should_be_created_when_age_is_between_18_and_65() throws Exception {
        Employee employee = new Employee("Employee", 20,"Male",30000.0);
        when(employeeRepository.createEmployee(employee)).thenReturn(employee);
        Employee employeeRsult = employeeService.createEmployee(employee);
        assertEquals(employeeRsult.getAge(),employee.getAge());
    }

    @Test
    void should_not_be_created_when_age_is_out_of_18_and_65() throws Exception {
        Employee employee = new Employee("Employee", 17,"Male",30000.0);
        assertThrows(IllegalAgeException.class, () -> {
            employeeService.createEmployee(employee);
        });
    }

    @Test
    void should_not_be_created_when_salary_is_lower_than_20000_and_age_is_larger_than_30() throws Exception {
        Employee employee = new Employee("Employee", 40, "Male", 1000.0);
        assertThrows(IllegalSalaryException.class, () -> {
            employeeService.createEmployee(employee);
        });
    }
}
