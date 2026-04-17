package com.los.service;

import com.los.model.entity.Loan;
import com.los.model.enums.LoanStatus;
import com.los.model.enums.LoanType;
import com.los.repository.LoanRepository;
import com.los.service.notification.NotificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanDecisionServiceTest {

    @Mock private LoanRepository loanRepository;
    @Mock private AgentService agentService;
    @Mock private NotificationService notificationService;

    @InjectMocks
    private LoanDecisionService decisionService;

    @Test
    void decideLoan_highValueLoanShouldGoUnderReview() {
        Loan loan = buildLoan("loan-1", new BigDecimal("600000"), LoanType.PERSONAL);
        when(loanRepository.findByIdForUpdate("loan-1")).thenReturn(Optional.of(loan));

        decisionService.decideLoan("loan-1");

        assertEquals(LoanStatus.UNDER_REVIEW, loan.getApplicationStatus());
        verify(agentService).assignAgentToLoan(loan);
    }

    @Test
    void decideLoan_businessLoanShouldGoUnderReview() {
        Loan loan = buildLoan("loan-2", new BigDecimal("100000"), LoanType.BUSINESS);
        when(loanRepository.findByIdForUpdate("loan-2")).thenReturn(Optional.of(loan));

        decisionService.decideLoan("loan-2");

        assertEquals(LoanStatus.UNDER_REVIEW, loan.getApplicationStatus());
        verify(agentService).assignAgentToLoan(loan);
    }

    @Test
    void decideLoan_shouldSkipAlreadyProcessedLoan() {
        Loan loan = buildLoan("loan-3", new BigDecimal("50000"), LoanType.PERSONAL);
        loan.setApplicationStatus(LoanStatus.APPROVED_BY_SYSTEM);
        when(loanRepository.findByIdForUpdate("loan-3")).thenReturn(Optional.of(loan));

        decisionService.decideLoan("loan-3");

        verify(loanRepository, never()).save(any());
    }

    @Test
    void decideLoan_shouldHandleMissingLoan() {
        when(loanRepository.findByIdForUpdate("missing")).thenReturn(Optional.empty());

        decisionService.decideLoan("missing");

        verify(loanRepository, never()).save(any());
    }

    @Test
    void decideLoan_normalLoanGetsSystemDecision() {
        Loan loan = buildLoan("loan-4", new BigDecimal("100000"), LoanType.PERSONAL);
        when(loanRepository.findByIdForUpdate("loan-4")).thenReturn(Optional.of(loan));

        decisionService.decideLoan("loan-4");

        LoanStatus status = loan.getApplicationStatus();
        assertTrue(
                status == LoanStatus.APPROVED_BY_SYSTEM || status == LoanStatus.REJECTED_BY_SYSTEM,
                "Expected APPROVED_BY_SYSTEM or REJECTED_BY_SYSTEM, got " + status);
        verify(loanRepository).save(loan);
    }

    private Loan buildLoan(String id, BigDecimal amount, LoanType type) {
        Loan loan = new Loan();
        loan.setLoanId(id);
        loan.setCustomerName("Test");
        loan.setCustomerPhone("+919876543210");
        loan.setLoanAmount(amount);
        loan.setLoanType(type);
        loan.setApplicationStatus(LoanStatus.APPLIED);
        return loan;
    }
}
