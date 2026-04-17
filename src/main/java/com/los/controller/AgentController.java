package com.los.controller;

import com.los.model.dto.DecisionRequest;
import com.los.model.dto.LoanResponse;
import com.los.model.entity.Loan;
import com.los.service.AgentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/agents")
@RequiredArgsConstructor
public class AgentController {

    private final AgentService agentService;

    @PutMapping("/{agentId}/loans/{loanId}/decision")
    public ResponseEntity<LoanResponse> makeDecision(
            @PathVariable Long agentId,
            @PathVariable String loanId,
            @Valid @RequestBody DecisionRequest request) {

        Loan loan = agentService.makeDecision(agentId, loanId, request.getDecision());
        return ResponseEntity.ok(LoanResponse.from(loan));
    }
}
