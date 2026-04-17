package com.los.service;

import com.los.model.entity.Loan;
import com.los.model.enums.LoanStatus;
import com.los.model.enums.LoanType;
import com.los.repository.LoanRepository;
import com.los.service.notification.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanDecisionService {

    private static final BigDecimal HIGH_VALUE_THRESHOLD = new BigDecimal("500000");

    private final LoanRepository loanRepository;
    private final AgentService agentService;
    private final NotificationService notificationService;

    @Transactional
    public void decideLoan(String loanId) {
        Optional<Loan> opt = loanRepository.findByIdForUpdate(loanId);
        if (opt.isEmpty()) return;

        Loan loan = opt.get();

        // another thread may have already processed it
        if (loan.getApplicationStatus() != LoanStatus.APPLIED) {
            log.debug("Loan {} already processed, skipping", loanId);
            return;
        }

        LoanStatus decision = applyRules(loan);
        loan.setApplicationStatus(decision);
        loanRepository.save(loan);

        log.info("Loan {} → {}", loanId, decision);

        handlePostDecision(loan, decision);
    }

    private LoanStatus applyRules(Loan loan) {
        if (loan.getLoanAmount().compareTo(HIGH_VALUE_THRESHOLD) > 0) {
            return LoanStatus.UNDER_REVIEW;
        }
        if (loan.getLoanType() == LoanType.BUSINESS) {
            return LoanStatus.UNDER_REVIEW;
        }

        int roll = ThreadLocalRandom.current().nextInt(100);
        return roll < 70 ? LoanStatus.APPROVED_BY_SYSTEM : LoanStatus.REJECTED_BY_SYSTEM;
    }

    private void handlePostDecision(Loan loan, LoanStatus decision) {
        if (decision == LoanStatus.UNDER_REVIEW) {
            try {
                agentService.assignAgentToLoan(loan);
            } catch (Exception e) {
                log.error("Could not assign agent for loan {}: {}", loan.getLoanId(), e.getMessage());
            }
        }

        if (decision == LoanStatus.APPROVED_BY_SYSTEM) {
            notificationService.sendSms(
                    loan.getCustomerPhone(),
                    "Your loan " + loan.getLoanId() + " has been approved!",
                    loan.getLoanId());
        }
    }
}
