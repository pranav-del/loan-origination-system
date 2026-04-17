package com.los.service;

import com.los.exception.AgentNotAvailableException;
import com.los.exception.LoanNotFoundException;
import com.los.model.entity.Agent;
import com.los.model.entity.Loan;
import com.los.model.enums.LoanStatus;
import com.los.model.enums.LoanType;
import com.los.repository.AgentRepository;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgentServiceTest {

    @Mock private AgentRepository agentRepository;
    @Mock private LoanRepository loanRepository;
    @Mock private NotificationService notificationService;

    @InjectMocks
    private AgentService agentService;

    @Test
    void assignAgentToLoan_shouldAssignAndNotify() {
        Loan loan = buildLoan("loan-1", LoanStatus.UNDER_REVIEW);
        Agent agent = buildAgent(1L, "Sneha", null);

        when(agentRepository.findFirstByAvailableTrue()).thenReturn(Optional.of(agent));

        agentService.assignAgentToLoan(loan);

        assertFalse(agent.isAvailable());
        assertEquals(agent, loan.getAssignedAgent());
        verify(notificationService).sendPushNotification(eq("Sneha"), any(), eq("loan-1"));
    }

    @Test
    void assignAgentToLoan_shouldNotifyManagerToo() {
        Loan loan = buildLoan("loan-2", LoanStatus.UNDER_REVIEW);
        Agent manager = buildAgent(1L, "Ravi", null);
        Agent agent = buildAgent(2L, "Sneha", manager);

        when(agentRepository.findFirstByAvailableTrue()).thenReturn(Optional.of(agent));

        agentService.assignAgentToLoan(loan);

        verify(notificationService).sendPushNotification(eq("Sneha"), any(), eq("loan-2"));
        verify(notificationService).sendPushNotification(eq("Ravi"), any(), eq("loan-2"));
    }

    @Test
    void assignAgentToLoan_shouldThrowWhenNoAgentAvailable() {
        Loan loan = buildLoan("loan-3", LoanStatus.UNDER_REVIEW);
        when(agentRepository.findFirstByAvailableTrue()).thenReturn(Optional.empty());

        assertThrows(AgentNotAvailableException.class, () -> agentService.assignAgentToLoan(loan));
    }

    @Test
    void makeDecision_approveShouldUpdateStatusAndNotifyCustomer() {
        Agent agent = buildAgent(1L, "Sneha", null);
        Loan loan = buildLoan("loan-4", LoanStatus.UNDER_REVIEW);
        loan.setAssignedAgent(agent);

        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(loanRepository.findById("loan-4")).thenReturn(Optional.of(loan));
        when(loanRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Loan result = agentService.makeDecision(1L, "loan-4", "APPROVE");

        assertEquals(LoanStatus.APPROVED_BY_AGENT, result.getApplicationStatus());
        assertTrue(agent.isAvailable());
        verify(notificationService).sendSms(eq("+919999999999"), any(), eq("loan-4"));
    }

    @Test
    void makeDecision_rejectShouldNotSendSms() {
        Agent agent = buildAgent(1L, "Sneha", null);
        Loan loan = buildLoan("loan-5", LoanStatus.UNDER_REVIEW);
        loan.setAssignedAgent(agent);

        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(loanRepository.findById("loan-5")).thenReturn(Optional.of(loan));
        when(loanRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Loan result = agentService.makeDecision(1L, "loan-5", "REJECT");

        assertEquals(LoanStatus.REJECTED_BY_AGENT, result.getApplicationStatus());
        verify(notificationService, never()).sendSms(any(), any(), any());
    }

    @Test
    void makeDecision_shouldThrowIfLoanNotUnderReview() {
        Agent agent = buildAgent(1L, "Sneha", null);
        Loan loan = buildLoan("loan-6", LoanStatus.APPLIED);
        loan.setAssignedAgent(agent);

        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(loanRepository.findById("loan-6")).thenReturn(Optional.of(loan));

        assertThrows(IllegalStateException.class,
                () -> agentService.makeDecision(1L, "loan-6", "APPROVE"));
    }

    @Test
    void makeDecision_shouldThrowIfWrongAgent() {
        Agent agent = buildAgent(1L, "Sneha", null);
        Agent otherAgent = buildAgent(2L, "Amit", null);
        Loan loan = buildLoan("loan-7", LoanStatus.UNDER_REVIEW);
        loan.setAssignedAgent(otherAgent);

        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(loanRepository.findById("loan-7")).thenReturn(Optional.of(loan));

        assertThrows(IllegalStateException.class,
                () -> agentService.makeDecision(1L, "loan-7", "APPROVE"));
    }

    @Test
    void makeDecision_shouldThrowIfLoanNotFound() {
        when(agentRepository.findById(1L)).thenReturn(Optional.of(buildAgent(1L, "Sneha", null)));
        when(loanRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(LoanNotFoundException.class,
                () -> agentService.makeDecision(1L, "missing", "APPROVE"));
    }

    private Loan buildLoan(String id, LoanStatus status) {
        Loan loan = new Loan();
        loan.setLoanId(id);
        loan.setCustomerName("Test Customer");
        loan.setCustomerPhone("+919999999999");
        loan.setLoanAmount(new BigDecimal("200000"));
        loan.setLoanType(LoanType.HOME);
        loan.setApplicationStatus(status);
        return loan;
    }

    private Agent buildAgent(Long id, String name, Agent manager) {
        Agent agent = new Agent();
        agent.setAgentId(id);
        agent.setName(name);
        agent.setManager(manager);
        agent.setAvailable(true);
        return agent;
    }
}
