package com.lms.service;

import com.lms.dto.*;
import com.lms.entity.*;
import com.lms.repository.*;
import com.lms.exception.ValidationException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DisbursementScheduleServiceTest {
    
    @Mock
    private LoanRepositoryV2 loanRepository;
    
    @Mock
    private DisbursementRepository disbursementRepository;
    
    @Mock
    private KFSService kfsService;
    
    @InjectMocks
    private DisbursementScheduleService disbursementScheduleService;
    
    private LoanEntityV2 testLoan;
    private CustomerEntity testCustomer;
    
    @BeforeEach
    void setUp() {
        testCustomer = new CustomerEntity();
        testCustomer.setCustomerId("C1001");
        testCustomer.setName("Test Customer");
        
        testLoan = new LoanEntityV2();
        testLoan.setLoanId("CALC-TEST123");
        testLoan.setCustomer(testCustomer);
        testLoan.setSanctionAmount(new BigDecimal("500000"));
        testLoan.setSanctionedDate(LocalDate.of(2025, 1, 1));
        testLoan.setTenureMonths(60);
        testLoan.setLoanType(LoanEntityV2.LoanType.FIXED_TENURE);
        testLoan.setStatus(LoanEntityV2.LoanStatus.ACTIVE);
    }
    
    @Test
    void testGetDisbursementSchedule_Success() {
        // Given
        String loanId = "CALC-TEST123";
        when(loanRepository.findById(loanId)).thenReturn(Optional.of(testLoan));
        
        DisbursementEntity actualDisbursement = createDisbursementEntity(1L, new BigDecimal("200000"), 
            LocalDate.of(2025, 1, 15), true);
        DisbursementEntity futureDisbursement = createDisbursementEntity(2L, new BigDecimal("300000"), 
            LocalDate.of(2025, 3, 1), false);
        
        when(disbursementRepository.findByLoanLoanIdOrderByDisbursementDateAsc(loanId))
            .thenReturn(Arrays.asList(actualDisbursement, futureDisbursement));
        
        // When
        DisbursementScheduleResponse response = disbursementScheduleService.getDisbursementSchedule(loanId);
        
        // Then
        assertNotNull(response);
        assertEquals(loanId, response.getLoanId());
        assertEquals(1, response.getActualDisbursements().size());
        assertEquals(1, response.getFutureDisbursements().size());
        
        DisbursementScheduleResponse.DisbursementSummary summary = response.getSummary();
        assertEquals(new BigDecimal("500000"), summary.getSanctionAmount());
        assertEquals(new BigDecimal("200000"), summary.getTotalActualDisbursed());
        assertEquals(new BigDecimal("300000"), summary.getTotalFuturePlanned());
        assertEquals(BigDecimal.ZERO, summary.getRemainingAmount());
        assertFalse(summary.isFullyDisbursed());
    }
    
    @Test
    void testUpdateFutureDisbursements_PartialDisbursementScenario() {
        // Test Case: Planned ₹2,00,000 in Jan, Actual ₹1,00,000 in Jan, 
        // Edited: Remaining ₹1,00,000 moved to Feb
        
        // Given
        String loanId = "CALC-TEST123";
        testLoan.setSanctionAmount(new BigDecimal("200000"));
        when(loanRepository.findById(loanId)).thenReturn(Optional.of(testLoan));
        
        // Actual disbursement of ₹1,00,000 in Jan
        DisbursementEntity actualDisbursement = createDisbursementEntity(1L, new BigDecimal("100000"), 
            LocalDate.of(2025, 1, 15), true);
        when(disbursementRepository.findByLoanLoanIdAndIsActualTrueOrderByDisbursementDateAsc(loanId))
            .thenReturn(Arrays.asList(actualDisbursement));
        
        // Remove existing future disbursements
        when(disbursementRepository.findByLoanLoanIdAndIsActualFalseOrderByDisbursementDateAsc(loanId))
            .thenReturn(Arrays.asList());
        
        // Create request for remaining ₹1,00,000 in Feb
        FutureDisbursementRequest futureRequest = new FutureDisbursementRequest();
        futureRequest.setDisbursedAmount(new BigDecimal("100000"));
        futureRequest.setDisbursementDate(LocalDate.of(2025, 2, 1));
        futureRequest.setMode(DisbursementEntity.DisbursementMode.NEFT);
        
        DisbursementScheduleUpdateRequest request = new DisbursementScheduleUpdateRequest();
        request.setFutureDisbursements(Arrays.asList(futureRequest));
        request.setUpdatedBy("TEST_USER");
        
        // Mock save operations
        when(disbursementRepository.saveAll(any())).thenReturn(Arrays.asList());
        
        // Mock the final getDisbursementSchedule call
        DisbursementEntity newFutureDisbursement = createDisbursementEntity(2L, new BigDecimal("100000"), 
            LocalDate.of(2025, 2, 1), false);
        when(disbursementRepository.findByLoanLoanIdOrderByDisbursementDateAsc(loanId))
            .thenReturn(Arrays.asList(actualDisbursement, newFutureDisbursement));
        
        // When
        DisbursementScheduleResponse response = disbursementScheduleService.updateFutureDisbursements(loanId, request);
        
        // Then
        verify(kfsService).autoGenerateKFS(loanId, KFSTriggerEvent.DISBURSEMENT_CHANGE, "TEST_USER");
        assertNotNull(response);
        assertEquals(1, response.getActualDisbursements().size());
        assertEquals(1, response.getFutureDisbursements().size());
        
        // Verify amounts
        assertEquals(new BigDecimal("100000"), response.getActualDisbursements().get(0).getAmount());
        assertEquals(new BigDecimal("100000"), response.getFutureDisbursements().get(0).getAmount());
    }
    
    @Test
    void testUpdateFutureDisbursements_DateChangeScenario() {
        // Test Case: Planned ₹2,00,000 on 1 Jan, Actual ₹2,00,000 on 15 Jan
        // This tests date sensitivity and broken period interest implications
        
        // Given
        String loanId = "CALC-TEST123";
        testLoan.setSanctionAmount(new BigDecimal("200000"));
        when(loanRepository.findById(loanId)).thenReturn(Optional.of(testLoan));
        
        // Actual disbursement on different date
        DisbursementEntity actualDisbursement = createDisbursementEntity(1L, new BigDecimal("200000"), 
            LocalDate.of(2025, 1, 15), true); // 15th instead of 1st
        when(disbursementRepository.findByLoanLoanIdAndIsActualTrueOrderByDisbursementDateAsc(loanId))
            .thenReturn(Arrays.asList(actualDisbursement));
        
        when(disbursementRepository.findByLoanLoanIdAndIsActualFalseOrderByDisbursementDateAsc(loanId))
            .thenReturn(Arrays.asList());
        
        // No future disbursements needed (fully disbursed)
        DisbursementScheduleUpdateRequest request = new DisbursementScheduleUpdateRequest();
        request.setFutureDisbursements(Arrays.asList());
        request.setUpdatedBy("TEST_USER");
        
        when(disbursementRepository.saveAll(any())).thenReturn(Arrays.asList());
        when(disbursementRepository.findByLoanLoanIdOrderByDisbursementDateAsc(loanId))
            .thenReturn(Arrays.asList(actualDisbursement));
        
        // When
        DisbursementScheduleResponse response = disbursementScheduleService.updateFutureDisbursements(loanId, request);
        
        // Then
        verify(kfsService).autoGenerateKFS(loanId, KFSTriggerEvent.DISBURSEMENT_CHANGE, "TEST_USER");
        assertNotNull(response);
        assertEquals(1, response.getActualDisbursements().size());
        assertEquals(0, response.getFutureDisbursements().size());
        assertTrue(response.getSummary().isFullyDisbursed());
    }
    
    @Test
    void testUpdateFutureDisbursements_FutureEditScenario() {
        // Test Case: Planned ₹1,00,000 each in Jan, Apr, Jul
        // Actual ₹1,00,000 in Jan, Edited: Apr disbursement shifted to May
        
        // Given
        String loanId = "CALC-TEST123";
        testLoan.setSanctionAmount(new BigDecimal("300000"));
        when(loanRepository.findById(loanId)).thenReturn(Optional.of(testLoan));
        
        // Actual disbursement in Jan
        DisbursementEntity actualDisbursement = createDisbursementEntity(1L, new BigDecimal("100000"), 
            LocalDate.of(2025, 1, 15), true);
        when(disbursementRepository.findByLoanLoanIdAndIsActualTrueOrderByDisbursementDateAsc(loanId))
            .thenReturn(Arrays.asList(actualDisbursement));
        
        // Remove existing future disbursements (Apr and Jul)
        when(disbursementRepository.findByLoanLoanIdAndIsActualFalseOrderByDisbursementDateAsc(loanId))
            .thenReturn(Arrays.asList());
        
        // Create new future disbursements: May and Jul
        FutureDisbursementRequest mayDisbursement = new FutureDisbursementRequest();
        mayDisbursement.setDisbursedAmount(new BigDecimal("100000"));
        mayDisbursement.setDisbursementDate(LocalDate.of(2025, 5, 1)); // Shifted from Apr to May
        mayDisbursement.setMode(DisbursementEntity.DisbursementMode.NEFT);
        
        FutureDisbursementRequest julDisbursement = new FutureDisbursementRequest();
        julDisbursement.setDisbursedAmount(new BigDecimal("100000"));
        julDisbursement.setDisbursementDate(LocalDate.of(2025, 7, 1));
        julDisbursement.setMode(DisbursementEntity.DisbursementMode.NEFT);
        
        DisbursementScheduleUpdateRequest request = new DisbursementScheduleUpdateRequest();
        request.setFutureDisbursements(Arrays.asList(mayDisbursement, julDisbursement));
        request.setUpdatedBy("TEST_USER");
        
        when(disbursementRepository.saveAll(any())).thenReturn(Arrays.asList());
        
        // Mock final response
        DisbursementEntity futureMay = createDisbursementEntity(2L, new BigDecimal("100000"), 
            LocalDate.of(2025, 5, 1), false);
        DisbursementEntity futureJul = createDisbursementEntity(3L, new BigDecimal("100000"), 
            LocalDate.of(2025, 7, 1), false);
        when(disbursementRepository.findByLoanLoanIdOrderByDisbursementDateAsc(loanId))
            .thenReturn(Arrays.asList(actualDisbursement, futureMay, futureJul));
        
        // When
        DisbursementScheduleResponse response = disbursementScheduleService.updateFutureDisbursements(loanId, request);
        
        // Then
        verify(kfsService).autoGenerateKFS(loanId, KFSTriggerEvent.DISBURSEMENT_CHANGE, "TEST_USER");
        assertNotNull(response);
        assertEquals(1, response.getActualDisbursements().size());
        assertEquals(2, response.getFutureDisbursements().size());
        
        // Verify dates are correct
        assertEquals(LocalDate.of(2025, 1, 15), response.getActualDisbursements().get(0).getDisbursementDate());
        assertEquals(LocalDate.of(2025, 5, 1), response.getFutureDisbursements().get(0).getDisbursementDate());
        assertEquals(LocalDate.of(2025, 7, 1), response.getFutureDisbursements().get(1).getDisbursementDate());
    }
    
    @Test
    void testUpdateFutureDisbursements_ValidationError_ExceedsSanctionAmount() {
        // Given
        String loanId = "CALC-TEST123";
        testLoan.setSanctionAmount(new BigDecimal("200000"));
        when(loanRepository.findById(loanId)).thenReturn(Optional.of(testLoan));
        
        // Actual disbursement of ₹100,000
        when(disbursementRepository.findByLoanLoanIdAndIsActualTrueOrderByDisbursementDateAsc(loanId))
            .thenReturn(Arrays.asList(createDisbursementEntity(1L, new BigDecimal("100000"), 
                LocalDate.of(2025, 1, 15), true)));
        
        // Try to add future disbursement of ₹150,000 (total would be ₹250,000 > ₹200,000)
        FutureDisbursementRequest futureRequest = new FutureDisbursementRequest();
        futureRequest.setDisbursedAmount(new BigDecimal("150000"));
        futureRequest.setDisbursementDate(LocalDate.of(2025, 3, 1));
        futureRequest.setMode(DisbursementEntity.DisbursementMode.NEFT);
        
        DisbursementScheduleUpdateRequest request = new DisbursementScheduleUpdateRequest();
        request.setFutureDisbursements(Arrays.asList(futureRequest));
        request.setUpdatedBy("TEST_USER");
        
        // When & Then
        ValidationException exception = assertThrows(ValidationException.class, 
            () -> disbursementScheduleService.updateFutureDisbursements(loanId, request));
        
        assertTrue(exception.getMessage().contains("exceeds sanctioned amount"));
    }
    
    @Test
    void testUpdateFutureDisbursements_ValidationError_PastDate() {
        // Given
        String loanId = "CALC-TEST123";
        when(loanRepository.findById(loanId)).thenReturn(Optional.of(testLoan));
        when(disbursementRepository.findByLoanLoanIdAndIsActualTrueOrderByDisbursementDateAsc(loanId))
            .thenReturn(Arrays.asList());
        
        // Try to add future disbursement with past date
        FutureDisbursementRequest futureRequest = new FutureDisbursementRequest();
        futureRequest.setDisbursedAmount(new BigDecimal("100000"));
        futureRequest.setDisbursementDate(LocalDate.of(2024, 12, 1)); // Past date
        futureRequest.setMode(DisbursementEntity.DisbursementMode.NEFT);
        
        DisbursementScheduleUpdateRequest request = new DisbursementScheduleUpdateRequest();
        request.setFutureDisbursements(Arrays.asList(futureRequest));
        request.setUpdatedBy("TEST_USER");
        
        // When & Then
        ValidationException exception = assertThrows(ValidationException.class, 
            () -> disbursementScheduleService.updateFutureDisbursements(loanId, request));
        
        assertTrue(exception.getMessage().contains("must be after today"));
    }
    
    @Test
    void testMarkDisbursementAsActual_Success() {
        // Given
        String loanId = "CALC-TEST123";
        Long disbursementId = 1L;
        
        DisbursementEntity plannedDisbursement = createDisbursementEntity(disbursementId, 
            new BigDecimal("100000"), LocalDate.of(2025, 3, 1), false);
        plannedDisbursement.setLoan(testLoan);
        
        when(disbursementRepository.findById(disbursementId)).thenReturn(Optional.of(plannedDisbursement));
        when(disbursementRepository.getTotalDisbursedAmount(loanId)).thenReturn(new BigDecimal("50000"));
        when(disbursementRepository.save(any(DisbursementEntity.class))).thenReturn(plannedDisbursement);
        
        // When
        DisbursementEntity result = disbursementScheduleService.markDisbursementAsActual(loanId, disbursementId, "TEST_USER");
        
        // Then
        assertTrue(result.getIsActual());
        assertEquals(new BigDecimal("150000"), result.getCumulativeBalance());
        verify(kfsService).autoGenerateKFS(loanId, KFSTriggerEvent.DISBURSEMENT_CHANGE, "TEST_USER");
    }
    
    private DisbursementEntity createDisbursementEntity(Long id, BigDecimal amount, LocalDate date, boolean isActual) {
        DisbursementEntity disbursement = new DisbursementEntity();
        disbursement.setDisbursementId(id);
        disbursement.setLoan(testLoan);
        disbursement.setDisbursedAmount(amount);
        disbursement.setDisbursementDate(date);
        disbursement.setMode(DisbursementEntity.DisbursementMode.NEFT);
        disbursement.setIsActual(isActual);
        disbursement.setCreatedAt(LocalDateTime.now());
        disbursement.setCreatedBy("TEST_SYSTEM");
        return disbursement;
    }
}
