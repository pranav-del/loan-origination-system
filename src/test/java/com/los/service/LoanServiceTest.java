package com.los.service;

import com.los.model.dto.LoanRequest;
import com.los.model.dto.LoanResponse;
import com.los.model.dto.StatusCountResponse;
import com.los.model.entity.Loan;
import com.los.model.enums.LoanStatus;
import com.los.model.enums.LoanType;
import com.los.repository.LoanRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @InjectMocks
    private LoanService loanService;

    @Test
    void submitLoan_shouldSaveAndReturnResponse() {
        LoanRequest request = new LoanRequest();
        request.setCustomerName("Rahul Mehta");
        request.setCustomerPhone("+919876543210");
        request.setLoanAmount(new BigDecimal("150000"));
        request.setLoanType(LoanType.PERSONAL);

        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanResponse response = loanService.submitLoan(request);

        assertNotNull(response.getLoanId());
        assertEquals("Rahul Mehta", response.getCustomerName());
        assertEquals(LoanStatus.APPLIED, response.getApplicationStatus());
        assertEquals(LoanType.PERSONAL, response.getLoanType());
        verify(loanRepository, times(1)).save(any(Loan.class));
    }

    @Test
    void getStatusCounts_shouldGroupCorrectly() {
        List<Object[]> mockData = List.of(
                new Object[]{LoanStatus.APPLIED, 5L},
                new Object[]{LoanStatus.APPROVED_BY_SYSTEM, 3L}
        );
        when(loanRepository.countByStatus()).thenReturn(mockData);

        List<StatusCountResponse> result = loanService.getStatusCounts();

        assertEquals(2, result.size());
        assertEquals("APPLIED", result.get(0).getStatus());
        assertEquals(5L, result.get(0).getCount());
    }

    @Test
    void getLoansByStatus_shouldReturnPaginatedResults() {
        Loan loan = buildLoan("test-id", "John", LoanStatus.APPLIED);
        Page<Loan> page = new PageImpl<>(List.of(loan), PageRequest.of(0, 10), 1);
        when(loanRepository.findByApplicationStatus(LoanStatus.APPLIED, PageRequest.of(0, 10)))
                .thenReturn(page);

        Page<LoanResponse> result = loanService.getLoansByStatus("APPLIED", 0, 10);

        assertEquals(1, result.getTotalElements());
        assertEquals("John", result.getContent().get(0).getCustomerName());
    }

    @Test
    void getLoansByStatus_shouldThrowOnInvalidStatus() {
        assertThrows(IllegalArgumentException.class,
                () -> loanService.getLoansByStatus("INVALID_STATUS", 0, 10));
    }

    private Loan buildLoan(String id, String name, LoanStatus status) {
        Loan loan = new Loan();
        loan.setLoanId(id);
        loan.setCustomerName(name);
        loan.setCustomerPhone("+919999999999");
        loan.setLoanAmount(new BigDecimal("100000"));
        loan.setLoanType(LoanType.PERSONAL);
        loan.setApplicationStatus(status);
        return loan;
    }
}
