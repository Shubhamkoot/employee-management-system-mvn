package com.example.employeemanagement.repository;

import com.example.employeemanagement.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // Check if an email exists (to enforce uniqueness in application logic before database insert)
    boolean existsByEmail(String email);

    // Query to check email uniqueness except for a specific employee ID (for updates)
    boolean existsByEmailAndIdNot(String email, Long id);

    // Search employees by department (case-insensitive, partial match)
    List<Employee> findByDepartmentContainingIgnoreCase(String department);

    // Search employees by first name or last name (case-insensitive, partial match)
    List<Employee> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String firstName, String lastName);
}
