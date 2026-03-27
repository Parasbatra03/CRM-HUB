package com.crm.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "sales_reports")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SalesReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sales_person_id", nullable = false)
    private Long salesPersonId;

    @Builder.Default
    @Column(nullable = false)
    private LocalDate reportDate = LocalDate.now();

    @Builder.Default
    @Column(nullable = false)
    private Integer totalLeads = 0;

    @Builder.Default
    @Column(nullable = false)
    private Integer newLeads = 0;

    @Builder.Default
    @Column(nullable = false)
    private Integer contactedLeads = 0;

    @Builder.Default
    @Column(nullable = false)
    private Integer qualifiedLeads = 0;

    @Builder.Default
    @Column(nullable = false)
    private Integer proposalLeads = 0;

    @Builder.Default
    @Column(nullable = false)
    private Integer closedLeads = 0;

    @Builder.Default
    @Column(nullable = false)
    private Integer lostLeads = 0;

    @Builder.Default
    @Column(precision = 15, scale = 2)
    private BigDecimal totalDealValue = BigDecimal.ZERO;

    @Builder.Default
    @Column(precision = 15, scale = 2)
    private BigDecimal closedDealValue = BigDecimal.ZERO;

    @Builder.Default
    @Column(precision = 5, scale = 2)
    private BigDecimal conversionRate = BigDecimal.ZERO;

    @Column(columnDefinition = "LONGTEXT")
    private String remarks;

    @Builder.Default
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Builder.Default
    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void calculateMetrics() {
        this.totalLeads = newLeads + contactedLeads + qualifiedLeads + 
                         proposalLeads + closedLeads + lostLeads;
        
        if (this.totalLeads > 0) {
            this.conversionRate = new BigDecimal(closedLeads)
                    .divide(new BigDecimal(totalLeads), 2, java.math.RoundingMode.HALF_UP)
                    .multiply(new BigDecimal(100));
        } else {
            this.conversionRate = BigDecimal.ZERO;
        }
    }
}
