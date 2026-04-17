package com.los.service;

import com.los.exception.AgentNotAvailableException;
import com.los.exception.LoanNotFoundException;
import com.los.model.entity.Agent;
import com.los.model.entity.Loan;
import com.los.model.enums.LoanStatus;
import com.los.repository.AgentRepository;
import com.los.repository.LoanRepository;
import com.los.service.notification.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AgentService {

    private final AgentRepository agentRepository;
    private final LoanRepository loanRepository;
    private final NotificationService notificationService;

    @Transactional
    public void assignAgentToLoan(Loan loan) {
        Agent agent = agentRepository.findFirstByAvailableTrue()
                .orElseThrow(() -> new AgentNotAvailableException("No available agents right now"));

        loan.setAssignedAgent(agent);
        agent.setAvailable(false);

        agentRepository.save(agent);
        loanRepository.save(loan);

        log.info("Assigned agent '{}' to loan {}", agent.getName(), loan.getLoanId());

        notificationService.sendPushNotification(
                agent.getName(),
                "New loan " + loan.getLoanId() + " assigned for your review",
                loan.getLoanId());

        if (agent.getManager() != null) {
            notificationService.sendPushNotification(
                    agent.getManager().getName(),
                    "Loan " + loan.getLoanId() + " assigned to " + agent.getName(),
                    loan.getLoanId());
        }
    }

    @Transactional
    public Loan makeDecision(Long agentId, String loanId, String decision) {
        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() -> new AgentNotAvailableException("Agent not found: " + agentId));

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new LoanNotFoundException("Loan not found: " + loanId));

        if (loan.getApplicationStatus() != LoanStatus.UNDER_REVIEW) {
            throw new IllegalStateException(
                    "Loan is not under review. Current status: " + loan.getApplicationStatus());
        }

        if (loan.getAssignedAgent() == null || !loan.getAssignedAgent().getAgentId().equals(agentId)) {
            throw new IllegalStateException("This loan is not assigned to agent " + agentId);
        }

        LoanStatus newStatus = "APPROVE".equals(decision)
                ? LoanStatus.APPROVED_BY_AGENT
                : LoanStatus.REJECTED_BY_AGENT;

        loan.setApplicationStatus(newStatus);
        agent.setAvailable(true);

        agentRepository.save(agent);
        Loan saved = loanRepository.save(loan);

        log.info("Agent '{}' decided {} for loan {}", agent.getName(), decision, loanId);

        if (newStatus == LoanStatus.APPROVED_BY_AGENT) {
            notificationService.sendSms(
                    loan.getCustomerPhone(),
                    "Congratulations! Your loan " + loanId + " has been approved.",
                    loanId);
        }

        return saved;
    }
}
