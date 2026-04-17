package com.los.controller;

import com.los.model.dto.TopCustomerResponse;
import com.los.service.LoanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final LoanService loanService;

    @GetMapping("/top")
    public ResponseEntity<List<TopCustomerResponse>> getTopCustomers() {
        return ResponseEntity.ok(loanService.getTopCustomers());
    }
}
