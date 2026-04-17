package com.los.repository;

import com.los.model.entity.Loan;
import com.los.model.enums.LoanStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, String> {

    Page<Loan> findByApplicationStatus(LoanStatus status, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT l FROM Loan l WHERE l.loanId = :loanId")
    Optional<Loan> findByIdForUpdate(@Param("loanId") String loanId);

    @Query("SELECT l.applicationStatus, COUNT(l) FROM Loan l GROUP BY l.applicationStatus")
    List<Object[]> countByStatus();

    @Query(value = "SELECT customer_name, COUNT(*) as cnt FROM loans " +
            "WHERE application_status IN ('APPROVED_BY_SYSTEM', 'APPROVED_BY_AGENT') " +
            "GROUP BY customer_name ORDER BY cnt DESC LIMIT 3",
            nativeQuery = true)
    List<Object[]> findTopCustomers();
}
