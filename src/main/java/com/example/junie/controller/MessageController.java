package com.example.junie.controller;

import com.example.junie.entity.Employee;
import com.example.junie.entity.Message;
import com.example.junie.repository.MessageRepository;
import com.example.junie.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
@Tag(name = "Messages", description = "Employee salary notification messages")
public class MessageController {

    private final MessageRepository messageRepository;
    private final EmployeeService employeeService;

    public MessageController(MessageRepository messageRepository, EmployeeService employeeService) {
        this.messageRepository = messageRepository;
        this.employeeService = employeeService;
    }

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('EMPLOYEE','MANAGER','ADMIN')")
    @Operation(summary = "Get all messages for the logged-in employee")
    public ResponseEntity<List<Message>> getMyMessages(Authentication authentication) {
        String email = authentication.getName();
        Employee employee = employeeService.getAllEmployees().stream()
                .filter(e -> e.getEmail().equals(email))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Employee not found for email: " + email));
        return ResponseEntity.ok(messageRepository.findByEmployee(employee));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all messages")
    public ResponseEntity<List<Message>> getAllMessages() {
        return ResponseEntity.ok(messageRepository.findAll());
    }
}
