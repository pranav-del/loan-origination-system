package com.los.service;

import com.los.model.entity.Loan;
import com.los.model.enums.LoanStatus;
import com.los.repository.LoanRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Slf4j
public class LoanProcessorService {

    private final LoanRepository loanRepository;
    private final LoanDecisionService decisionService;
    private final Executor executor;

    // tracks loans currently being processed so the scheduler doesn't double-submit
    private final Set<String> inProgress = ConcurrentHashMap.newKeySet();

    @Value("${loan-processor.batch-size:5}")
    private int batchSize;

    @Value("${loan-processor.min-processing-time:2000}")
    private int minProcessingTime;

    @Value("${loan-processor.max-processing-time:5000}")
    private int maxProcessingTime;

    public LoanProcessorService(LoanRepository loanRepository,
                                LoanDecisionService decisionService,
                                @Qualifier("loanProcessorExecutor") Executor executor) {
        this.loanRepository = loanRepository;
        this.decisionService = decisionService;
        this.executor = executor;
    }

    @Scheduled(fixedDelayString = "${loan-processor.pickup-delay:10000}")
    public void pickUpLoans() {
        List<Loan> pending = loanRepository
                .findByApplicationStatus(LoanStatus.APPLIED, PageRequest.of(0, batchSize))
                .getContent();

        if (pending.isEmpty()) return;

        log.info("Picked up {} loan(s) for processing", pending.size());

        for (Loan loan : pending) {
            String loanId = loan.getLoanId();
            if (inProgress.add(loanId)) {
                executor.execute(() -> {
                    try {
                        processLoan(loanId);
                    } finally {
                        inProgress.remove(loanId);
                    }
                });
            }
        }
    }

    private void processLoan(String loanId) {
        String thread = Thread.currentThread().getName();
        log.info("[{}] Processing loan {}", thread, loanId);

        int delay = ThreadLocalRandom.current().nextInt(minProcessingTime, maxProcessingTime);
        try {
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Interrupted while processing loan {}", loanId);
            return;
        }

        decisionService.decideLoan(loanId);
    }
}
