package com.crm.repository;

import com.crm.model.Lead;
import com.crm.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LeadRepository extends JpaRepository<Lead, Long> {
    List<Lead> findByAssignedTo(User user);
    List<Lead> findByStatus(Lead.Status status);
    List<Lead> findByCreatedBy(User user);
    List<Lead> findByActiveTrue();
    Optional<Lead> findByEmail(String email);
    
    @Query("SELECT l FROM Lead l WHERE l.assignedTo = :user OR l.createdBy = :user")
    List<Lead> findByAssignedToOrCreatedBy(@Param("user") User user);
    
    @Query("SELECT l FROM Lead l WHERE l.firstName LIKE %:searchTerm% " +
           "OR l.lastName LIKE %:searchTerm% " +
           "OR l.companyName LIKE %:searchTerm% " +
           "OR l.email LIKE %:searchTerm%")
    List<Lead> searchLeads(@Param("searchTerm") String searchTerm);
    
    @Query("SELECT COUNT(l) FROM Lead l WHERE l.status = :status AND l.assignedTo = :user")
    int countByStatusAndAssignedTo(@Param("status") Lead.Status status, @Param("user") User user);
    
    @Query("SELECT COUNT(l) FROM Lead l WHERE l.status = :status")
    long countByStatus(@Param("status") Lead.Status status);
    
    @Query("SELECT SUM(l.dealValue) FROM Lead l WHERE l.status = 'CLOSED' AND l.assignedTo = :user")
    BigDecimal sumClosedDealValueByUser(@Param("user") User user);
    
    @Query("SELECT SUM(l.dealValue) FROM Lead l WHERE l.status = 'CLOSED'")
    Double sumClosedDealValue();
    
    @Query("SELECT AVG(l.dealValue) FROM Lead l WHERE l.dealValue > 0")
    Double getAverageDealValue();
    
    @Query("SELECT l FROM Lead l WHERE l.followUpDate IS NOT NULL AND l.followUpDate >= CURRENT_TIMESTAMP ORDER BY l.followUpDate ASC")
    List<Lead> findLeadsWithUpcomingFollowUp();
    
    @Query("SELECT l.status, COUNT(l) FROM Lead l GROUP BY l.status")
    List<Object[]> countLeadsByStatus();
    
    List<Lead> findByNextFollowUpBeforeAndActiveTrue(LocalDateTime dateTime);
}
