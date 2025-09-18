package com.lms.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CalcLoanMappingService {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    public void createMapping(String calcLoanId, UUID actualLoanId) {
        String sql = "INSERT INTO calc_loan_mapping (calc_loan_id, actual_loan_id) VALUES (?, ?) " +
                    "ON CONFLICT (calc_loan_id) DO UPDATE SET actual_loan_id = EXCLUDED.actual_loan_id";
        jdbcTemplate.update(sql, calcLoanId, actualLoanId);
    }
    
    public UUID getActualLoanId(String calcLoanId) {
        String sql = "SELECT actual_loan_id FROM calc_loan_mapping WHERE calc_loan_id = ?";
        List<UUID> results = jdbcTemplate.query(sql, 
            (rs, rowNum) -> UUID.fromString(rs.getString("actual_loan_id")), 
            calcLoanId);
        return results.isEmpty() ? null : results.get(0);
    }
    
    public String getCalcLoanId(UUID actualLoanId) {
        String sql = "SELECT calc_loan_id FROM calc_loan_mapping WHERE actual_loan_id = ?";
        List<String> results = jdbcTemplate.query(sql, 
            (rs, rowNum) -> rs.getString("calc_loan_id"), 
            actualLoanId);
        return results.isEmpty() ? null : results.get(0);
    }
    
    public boolean hasMapping(String calcLoanId) {
        String sql = "SELECT COUNT(*) FROM calc_loan_mapping WHERE calc_loan_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, calcLoanId);
        return count != null && count > 0;
    }
}
