package com.example.junie.controller;

import com.example.junie.dto.PayrollRequest;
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
@RequestMapping("/api/payroll")
@Tag(name = "Payroll Management", description = "Payroll processing and approval")
public class PayrollController {

    private final PayrollService payrollService;
    private final EmployeeService employeeService;

    public PayrollController(PayrollService payrollService, EmployeeService employeeService) {
        this.payrollService = payrollService;
        this.employeeService = employeeService;
    }

    @PostMapping("/process")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Process payroll for a given month/year for all active employees")
    public ResponseEntity<List<Payslip>> processPayroll(@RequestBody PayrollRequest request) {
        List<Payslip> payslips = payrollService.processPayroll(request.getMonth(), request.getYear(), request.getInstitution());
        return ResponseEntity.ok(payslips);
    }

    @PostMapping("/approve/{month}/{year}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Approve payroll for a given month/year - updates status to PAID and generates messages")
    public ResponseEntity<List<Payslip>> approvePayroll(@PathVariable Integer month, @PathVariable Integer year) {
        List<Payslip> approvedPayslips = payrollService.approvePayroll(month, year);
        return ResponseEntity.ok(approvedPayslips);
    }

    @GetMapping("/{month}/{year}")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @Operation(summary = "Get all payslips for a given month/year")
    public ResponseEntity<List<Payslip>> getPayrollByMonthYear(@PathVariable Integer month, @PathVariable Integer year) {
        return ResponseEntity.ok(payrollService.getPayslipsByMonthAndYear(month, year));
    }
}
