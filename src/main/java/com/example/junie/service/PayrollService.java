package com.example.junie.service;

import com.example.junie.entity.Deduction;
import com.example.junie.entity.Employee;
import com.example.junie.entity.Payslip;
import com.example.junie.repository.DeductionRepository;
import com.example.junie.repository.EmployeeRepository;
import com.example.junie.repository.PayslipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class PayrollService {

    private final EmployeeRepository employeeRepository;
    private final DeductionRepository deductionRepository;
    private final PayslipRepository payslipRepository;

    public PayrollService(EmployeeRepository employeeRepository,
                          DeductionRepository deductionRepository,
                          PayslipRepository payslipRepository) {
        this.employeeRepository = employeeRepository;
        this.deductionRepository = deductionRepository;
        this.payslipRepository = payslipRepository;
    }

    @Transactional
    public List<Payslip> processPayroll(Integer month, Integer year, String institution) {
        List<Employee> activeEmployees = employeeRepository.findByStatus(Employee.EmployeeStatus.ACTIVE);
        if (activeEmployees.isEmpty()) {
            throw new RuntimeException("No active employees found");
        }

        // Fetch deduction rates
        double employeeTaxRate = getDeductionRate("EmployeeTax");
        double pensionRate = getDeductionRate("Pansion");
        double medicalInsuranceRate = getDeductionRate("MedicalInsurance");
        double othersRate = getDeductionRate("Others");
        double houseRate = getDeductionRate("House");
        double transportRate = getDeductionRate("Transport");

        List<Payslip> payslips = new ArrayList<>();

        for (Employee employee : activeEmployees) {
            // Prevent duplicate payroll
            if (payslipRepository.existsByEmployeeAndMonthAndYear(employee, month, year)) {
                continue; // Skip already processed employees
            }

            double baseSalary = employee.getSalary();

            // Gross salary = BaseSalary + House + Transport
            double houseAmount = baseSalary * houseRate / 100;
            double transportAmount = baseSalary * transportRate / 100;
            double grossSalary = baseSalary + houseAmount + transportAmount;

            // Deductions from base salary
            double taxAmount = baseSalary * employeeTaxRate / 100;
            double pensionAmount = baseSalary * pensionRate / 100;
            double medicalAmount = baseSalary * medicalInsuranceRate / 100;
            double othersAmount = baseSalary * othersRate / 100;

            double totalDeductions = taxAmount + pensionAmount + medicalAmount + othersAmount;

            // Ensure deductions don't exceed gross salary
            if (totalDeductions > grossSalary) {
                throw new RuntimeException("Total deductions exceed gross salary for employee: " + employee.getEmployeeId());
            }

            double netSalary = baseSalary - totalDeductions;

            Payslip payslip = Payslip.builder()
                    .employee(employee)
                    .baseSalary(baseSalary)
                    .houseAmount(houseAmount)
                    .transportAmount(transportAmount)
                    .grossSalary(grossSalary)
                    .taxAmount(taxAmount)
                    .pensionAmount(pensionAmount)
                    .medicalInsuranceAmount(medicalAmount)
                    .othersAmount(othersAmount)
                    .netSalary(netSalary)
                    .status(Payslip.PayslipStatus.PENDING)
                    .month(month)
                    .year(year)
                    .institution(institution)
                    .build();

            payslips.add(payslipRepository.save(payslip));
        }

        return payslips;
    }

    @Transactional
    public List<Payslip> approvePayroll(Integer month, Integer year) {
        List<Payslip> pendingPayslips = payslipRepository.findByMonthAndYearAndStatus(month, year, Payslip.PayslipStatus.PENDING);
        if (pendingPayslips.isEmpty()) {
            throw new RuntimeException("No pending payslips found for " + month + "/" + year);
        }

        for (Payslip payslip : pendingPayslips) {
            payslip.setStatus(Payslip.PayslipStatus.PAID);
            payslipRepository.save(payslip);
        }

        return pendingPayslips;
    }

    public List<Payslip> getPayslipsByMonthAndYear(Integer month, Integer year) {
        return payslipRepository.findByMonthAndYear(month, year);
    }

    public List<Payslip> getPayslipsByEmployee(Employee employee) {
        return payslipRepository.findByEmployee(employee);
    }

    public Payslip getPayslipByEmployeeAndMonthYear(Employee employee, Integer month, Integer year) {
        return payslipRepository.findByEmployeeAndMonthAndYear(employee, month, year)
                .orElseThrow(() -> new RuntimeException("Payslip not found for employee " + employee.getEmployeeId() + " for " + month + "/" + year));
    }

    private double getDeductionRate(String deductionName) {
        Deduction deduction = deductionRepository.findByDeductionName(deductionName)
                .orElseThrow(() -> new RuntimeException("Deduction not found: " + deductionName + ". Please configure all deductions first."));
        return deduction.getPercentage();
    }
}
