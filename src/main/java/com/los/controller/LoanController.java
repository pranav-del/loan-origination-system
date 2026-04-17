package com.los.controller;

import com.los.model.dto.LoanRequest;
import com.los.model.dto.LoanResponse;
import com.los.model.dto.StatusCountResponse;
import com.los.service.LoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @PostMapping("/loans")
    public ResponseEntity<LoanResponse> submitLoan(@Valid @RequestBody LoanRequest request) {
        LoanResponse response = loanService.submitLoan(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/loans")
    public ResponseEntity<Page<LoanResponse>> getLoansByStatus(
            @RequestParam String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(loanService.getLoansByStatus(status, page, size));
    }

    @GetMapping("/loans/status-count")
    public ResponseEntity<List<StatusCountResponse>> getStatusCounts() {
        return ResponseEntity.ok(loanService.getStatusCounts());
    }
}
