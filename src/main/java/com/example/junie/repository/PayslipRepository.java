package com.example.junie.repository;

import com.example.junie.entity.Employee;
import com.example.junie.entity.Payslip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PayslipRepository extends JpaRepository<Payslip, Long> {
    boolean existsByEmployeeAndMonthAndYear(Employee employee, Integer month, Integer year);
    List<Payslip> findByMonthAndYear(Integer month, Integer year);
    List<Payslip> findByEmployee(Employee employee);
    Optional<Payslip> findByEmployeeAndMonthAndYear(Employee employee, Integer month, Integer year);
    List<Payslip> findByMonthAndYearAndStatus(Integer month, Integer year, Payslip.PayslipStatus status);
}
