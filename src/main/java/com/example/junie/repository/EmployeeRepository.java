package com.example.junie.repository;

import com.example.junie.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByEmail(String email);
    Optional<Employee> findByEmployeeId(String employeeId);
    List<Employee> findByStatus(Employee.EmployeeStatus status);
    boolean existsByEmail(String email);
    boolean existsByEmployeeId(String employeeId);
}
