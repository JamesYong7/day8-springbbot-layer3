package com.example.demo;

import com.example.demo.Entity.Employee;
import com.example.demo.Exception.IllegalAgeException;
import com.example.demo.Exception.IllegalSalaryException;
import com.example.demo.Exception.IllegalStatusException;
import com.example.demo.Repository.EmployeeRepository;
import com.example.demo.Repository.IEmploymentRepository;
import com.example.demo.Service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTest {
    @Mock
    private IEmploymentRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void should_be_created_when_age_is_between_18_and_65() {
        Employee employee = new Employee("Employee", 20,"Male",30000.0);
        when(employeeRepository.save(employee)).thenReturn(employee);
        Employee employeeRsult = employeeService.createEmployee(employee);
        assertEquals(employeeRsult.getAge(),employee.getAge());
    }

    @Test
    void should_not_be_created_when_age_is_out_of_18_and_65() {
        Employee employee = new Employee("Employee", 17,"Male",30000.0);
        lenient().when(employeeRepository.save(employee)).thenThrow(new IllegalAgeException("Age must be between 18 and 65"));
        assertThrows(IllegalAgeException.class, () -> employeeService.createEmployee(employee));
    }

    @Test
    void should_not_be_created_when_salary_is_lower_than_20000_and_age_is_larger_than_30() {
        Employee employee = new Employee("Employee", 40, "Male", 1000.0);
        lenient().when(employeeRepository.save(employee)).thenThrow(new IllegalAgeException("Salary must be at least 20000 for employees older than 30"));
        assertThrows(IllegalSalaryException.class, () -> employeeService.createEmployee(employee));
    }

    @Test
    void should_set_status_to_active_when_employee_is_created() {
        Employee employee = new Employee("Employee", 20,"Male",30000.0);
        when(employeeRepository.save(employee)).thenReturn(employee);
        Employee employeeRsult = employeeService.createEmployee(employee);
        assertEquals(employee.getStatus(),employeeRsult.getStatus());
    }

    @Test
    void should_return_false_active_status_when_delete(){
        Employee employee = new Employee("Employee", 20,"Male",30000.0, true);
        assertTrue(employee.getStatus());
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));

        employeeService.deleteEmployee(1);

        verify(employeeRepository)
                .save(argThat(emp -> emp.getStatus().equals(false)));
    }

    @Test
    void should_throw_error_when_delete_inactive_employee(){
        Employee employee = new Employee("Employee", 20,"Male",30000.0, true);
        assertTrue(employee.getStatus());
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));

        employeeService.deleteEmployee(1);

        verify(employeeRepository)
                .save(argThat(emp -> emp.getStatus().equals(false)));
        lenient().when(employeeRepository.findById(1)).thenThrow(new IllegalStatusException("Employee is already inactive"));
        assertThrows(IllegalStatusException.class, () -> employeeService.deleteEmployee(1));
    }
}
