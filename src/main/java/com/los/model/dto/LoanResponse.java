package com.los.model.dto;

import com.los.model.entity.Loan;
import com.los.model.enums.LoanStatus;
import com.los.model.enums.LoanType;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class LoanResponse {

    private String loanId;
    private String customerName;
    private String customerPhone;
    private BigDecimal loanAmount;
    private LoanType loanType;
    private LoanStatus applicationStatus;
    private Long assignedAgentId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static LoanResponse from(Loan loan) {
        LoanResponse r = new LoanResponse();
        r.loanId = loan.getLoanId();
        r.customerName = loan.getCustomerName();
        r.customerPhone = loan.getCustomerPhone();
        r.loanAmount = loan.getLoanAmount();
        r.loanType = loan.getLoanType();
        r.applicationStatus = loan.getApplicationStatus();
        if (loan.getAssignedAgent() != null) {
            r.assignedAgentId = loan.getAssignedAgent().getAgentId();
        }
        r.createdAt = loan.getCreatedAt();
        r.updatedAt = loan.getUpdatedAt();
        return r;
    }
}
