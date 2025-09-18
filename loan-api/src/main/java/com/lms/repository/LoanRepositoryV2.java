package com.lms.repository;

import com.lms.entity.LoanEntityV2;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LoanRepositoryV2 extends JpaRepository<LoanEntityV2, String> {
    
    List<LoanEntityV2> findByCustomerCustomerId(String customerId);
    
    List<LoanEntityV2> findByCustomerCustomerIdAndStatus(String customerId, LoanEntityV2.LoanStatus status);
    
    @Query("SELECT l FROM LoanEntityV2 l WHERE l.customer.customerId = :customerId AND l.status = 'ACTIVE'")
    List<LoanEntityV2> findActiveLoansForCustomer(@Param("customerId") String customerId);
    
    @Query("SELECT l FROM LoanEntityV2 l " +
           "LEFT JOIN FETCH l.ratePhases rp " +
           "LEFT JOIN FETCH l.disbursements d " +
           "LEFT JOIN FETCH l.charges c " +
           "WHERE l.loanId = :loanId")
    Optional<LoanEntityV2> findLoanWithDetails(@Param("loanId") String loanId);
    
    @Query("SELECT COUNT(l) FROM LoanEntityV2 l WHERE l.customer.customerId = :customerId AND l.status = 'ACTIVE'")
    Long countActiveLoansForCustomer(@Param("customerId") String customerId);
    
    @Query("SELECT MAX(CAST(SUBSTRING(l.loanId, 2) AS int)) FROM LoanEntityV2 l WHERE l.loanId LIKE 'L%'")
    Optional<Integer> findMaxLoanNumber();
}
