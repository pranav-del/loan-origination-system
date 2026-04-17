package com.los.service;

import com.los.model.dto.LoanRequest;
import com.los.model.dto.LoanResponse;
import com.los.model.dto.StatusCountResponse;
import com.los.model.dto.TopCustomerResponse;
import com.los.model.entity.Loan;
import com.los.model.enums.LoanStatus;
import com.los.repository.LoanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LoanService {

    private final LoanRepository loanRepository;

    @Transactional
    public LoanResponse submitLoan(LoanRequest request) {
        Loan loan = new Loan();
        loan.setLoanId(UUID.randomUUID().toString());
        loan.setCustomerName(request.getCustomerName());
        loan.setCustomerPhone(request.getCustomerPhone());
        loan.setLoanAmount(request.getLoanAmount());
        loan.setLoanType(request.getLoanType());
        loan.setApplicationStatus(LoanStatus.APPLIED);

        Loan saved = loanRepository.save(loan);
        return LoanResponse.from(saved);
    }

    public List<StatusCountResponse> getStatusCounts() {
        return loanRepository.countByStatus().stream()
                .map(row -> new StatusCountResponse(row[0].toString(), (Long) row[1]))
                .collect(Collectors.toList());
    }

    public List<TopCustomerResponse> getTopCustomers() {
        return loanRepository.findTopCustomers().stream()
                .map(row -> new TopCustomerResponse(
                        (String) row[0],
                        ((Number) row[1]).longValue()))
                .collect(Collectors.toList());
    }

    public Page<LoanResponse> getLoansByStatus(String status, int page, int size) {
        LoanStatus loanStatus = LoanStatus.valueOf(status.toUpperCase());
        return loanRepository
                .findByApplicationStatus(loanStatus, PageRequest.of(page, size))
                .map(LoanResponse::from);
    }
}
