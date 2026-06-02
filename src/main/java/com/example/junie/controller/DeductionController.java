package com.example.junie.controller;

import com.example.junie.dto.DeductionRequest;
import com.example.junie.entity.Deduction;
import com.example.junie.service.DeductionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/deductions")
@Tag(name = "Deduction Management", description = "CRUD operations for deductions and taxes")
public class DeductionController {

    private final DeductionService deductionService;

    public DeductionController(DeductionService deductionService) {
        this.deductionService = deductionService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @Operation(summary = "Create a new deduction")
    public ResponseEntity<Deduction> createDeduction(@RequestBody DeductionRequest request) {
        return ResponseEntity.ok(deductionService.createDeduction(request));
    }

    @GetMapping
    @Operation(summary = "Get all deductions")
    public ResponseEntity<List<Deduction>> getAllDeductions() {
        return ResponseEntity.ok(deductionService.getAllDeductions());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get deduction by ID")
    public ResponseEntity<Deduction> getDeductionById(@PathVariable Long id) {
        return ResponseEntity.ok(deductionService.getDeductionById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @Operation(summary = "Update a deduction")
    public ResponseEntity<Deduction> updateDeduction(@PathVariable Long id, @RequestBody DeductionRequest request) {
        return ResponseEntity.ok(deductionService.updateDeduction(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    @Operation(summary = "Delete a deduction")
    public ResponseEntity<Void> deleteDeduction(@PathVariable Long id) {
        deductionService.deleteDeduction(id);
        return ResponseEntity.noContent().build();
    }
}
