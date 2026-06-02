package com.example.junie.controller;

import com.example.junie.entity.Employee;
import com.example.junie.entity.Payslip;
import com.example.junie.service.EmployeeService;
import com.example.junie.service.PayrollService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payslip")
@Tag(name = "Payslip Management", description = "Employee payslip viewing and download")
public class PayslipController {

    private final PayrollService payrollService;
    private final EmployeeService employeeService;

    public PayslipController(PayrollService payrollService, EmployeeService employeeService) {
        this.payrollService = payrollService;
        this.employeeService = employeeService;
    }

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('EMPLOYEE','MANAGER','ADMIN')")
    @Operation(summary = "Get all payslips for the logged-in employee")
    public ResponseEntity<List<Payslip>> getMyPayslips(Authentication authentication) {
        String email = authentication.getName();
        Employee employee = employeeService.getAllEmployees().stream()
                .filter(e -> e.getEmail().equals(email))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Employee not found for email: " + email));
        return ResponseEntity.ok(payrollService.getPayslipsByEmployee(employee));
    }

    @GetMapping("/my/{month}/{year}")
    @PreAuthorize("hasAnyRole('EMPLOYEE','MANAGER','ADMIN')")
    @Operation(summary = "Get payslip for a specific month/year for the logged-in employee")
    public ResponseEntity<Payslip> getMyPayslipByMonthYear(
            Authentication authentication,
            @PathVariable Integer month,
            @PathVariable Integer year) {
        String email = authentication.getName();
        Employee employee = employeeService.getAllEmployees().stream()
                .filter(e -> e.getEmail().equals(email))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Employee not found for email: " + email));
        return ResponseEntity.ok(payrollService.getPayslipByEmployeeAndMonthYear(employee, month, year));
    }

    @GetMapping("/my/pending")
    @PreAuthorize("hasAnyRole('EMPLOYEE','MANAGER','ADMIN')")
    @Operation(summary = "View pending salary payments for the logged-in employee")
    public ResponseEntity<List<Payslip>> getMyPendingPayslips(Authentication authentication) {
        String email = authentication.getName();
        Employee employee = employeeService.getAllEmployees().stream()
                .filter(e -> e.getEmail().equals(email))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Employee not found for email: " + email));
        List<Payslip> allPayslips = payrollService.getPayslipsByEmployee(employee);
        List<Payslip> pending = allPayslips.stream()
                .filter(p -> p.getStatus() == Payslip.PayslipStatus.PENDING)
                .toList();
        return ResponseEntity.ok(pending);
    }
}
