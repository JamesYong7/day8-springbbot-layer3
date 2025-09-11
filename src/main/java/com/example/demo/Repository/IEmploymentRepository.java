package com.example.demo.Repository;

import com.example.demo.Entity.Employee;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IEmploymentRepository extends JpaRepository<Employee, Integer> {
    List<Employee> findByGender(String gender, Pageable pageable);

    List<Employee> findByGender(String gender);

}
