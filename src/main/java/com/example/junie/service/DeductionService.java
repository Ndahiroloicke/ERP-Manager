package com.example.junie.service;

import com.example.junie.dto.DeductionRequest;
import com.example.junie.entity.Deduction;
import com.example.junie.repository.DeductionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeductionService {

    private final DeductionRepository deductionRepository;

    public DeductionService(DeductionRepository deductionRepository) {
        this.deductionRepository = deductionRepository;
    }

    public Deduction createDeduction(DeductionRequest request) {
        if (deductionRepository.existsByDeductionName(request.getDeductionName())) {
            throw new RuntimeException("Deduction with name " + request.getDeductionName() + " already exists");
        }
        Deduction deduction = Deduction.builder()
                .deductionName(request.getDeductionName())
                .percentage(request.getPercentage())
                .build();
        return deductionRepository.save(deduction);
    }

    public List<Deduction> getAllDeductions() {
        return deductionRepository.findAll();
    }

    public Deduction getDeductionById(Long id) {
        return deductionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Deduction not found with id: " + id));
    }

    public Deduction updateDeduction(Long id, DeductionRequest request) {
        Deduction deduction = getDeductionById(id);
        if (request.getDeductionName() != null) deduction.setDeductionName(request.getDeductionName());
        if (request.getPercentage() != null) deduction.setPercentage(request.getPercentage());
        return deductionRepository.save(deduction);
    }

    public void deleteDeduction(Long id) {
        deductionRepository.deleteById(id);
    }

    public Deduction getDeductionByName(String name) {
        return deductionRepository.findByDeductionName(name)
                .orElseThrow(() -> new RuntimeException("Deduction not found: " + name));
    }
}
