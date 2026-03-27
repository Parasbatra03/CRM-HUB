package com.crm.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "leads")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lead {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String firstName;

    @Column(nullable = false, length = 100)
    private String lastName;

    @Column(length = 150)
    private String companyName;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(length = 20)
    private String phoneNumber;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.NEW;

    @Column(precision = 15, scale = 2)
    private BigDecimal dealValue;

    @Column(columnDefinition = "LONGTEXT")
    private String notes;

    @Column(length = 100)
    private String source;

    @Column(name = "assigned_to")
    private Long assignedTo;

    @Column(name = "created_by", nullable = false)
    private Long createdBy;

    @Builder.Default
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Builder.Default
    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @Column
    private LocalDate followUpDate;

    @Column
    private LocalDateTime lastFollowUp;

    @Column
    private LocalDateTime nextFollowUp;

    @Builder.Default
    @Column(nullable = false)
    private Boolean active = true;

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum Status {
        NEW("New", "Recently added lead"),
        CONTACTED("Contacted", "Initial contact made"),
        QUALIFIED("Qualified", "Lead qualified for sale"),
        PROPOSAL("Proposal", "Proposal sent to lead"),
        NEGOTIATION("Negotiation", "Terms being negotiated"),
        CLOSED("Closed", "Deal closed"),
        LOST("Lost", "Lead lost to competitor");

        private final String displayName;
        private final String description;

        Status(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getDescription() {
            return description;
        }
    }
}
