package com.lms.repository;

import com.lms.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<CustomerEntity, String> {
    
    Optional<CustomerEntity> findByEmail(String email);
    
    Optional<CustomerEntity> findByPhone(String phone);
    
    List<CustomerEntity> findByIsActiveTrue();
    
    @Query("SELECT c FROM CustomerEntity c WHERE " +
           "LOWER(c.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "c.email LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "c.phone LIKE CONCAT('%', :searchTerm, '%') OR " +
           "c.customerId LIKE UPPER(CONCAT('%', :searchTerm, '%'))")
    List<CustomerEntity> searchCustomers(@Param("searchTerm") String searchTerm);
    
    @Query("SELECT c FROM CustomerEntity c JOIN c.loans l WHERE l.status = 'ACTIVE'")
    List<CustomerEntity> findCustomersWithActiveLoans();
}
