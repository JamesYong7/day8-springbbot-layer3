package com.example.demo.Service.mapper;

import com.example.demo.DTO.EmployeeRequest;
import com.example.demo.DTO.EmployeeResponse;
import com.example.demo.Entity.Employee;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EmployeeMapper {
    public EmployeeResponse toResponse(Employee employee) {
        EmployeeResponse response = new EmployeeResponse();
        BeanUtils.copyProperties(employee, response);
        return response;
    }

    public List<EmployeeResponse> toResponseList(List<Employee> employees) {
        EmployeeResponse response = new EmployeeResponse();
        return employees.stream()
                .map(this::toResponse)
                .toList();
    }

    public Employee toEntity(EmployeeRequest request) {
        Employee employee = new Employee();
        BeanUtils.copyProperties(request, employee);
        return employee;
    }

}
