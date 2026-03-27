package com.crm.controller;

import com.crm.model.Lead;
import com.crm.model.User;
import com.crm.repository.LeadRepository;
import com.crm.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/leads")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8080", "http://localhost:5500", "file://"})
public class LeadController {

    @Autowired
    private LeadRepository leadRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Get all leads (role-based filtering)
     * - ADMIN/MANAGER: sees all leads
     * - SALES: sees only assigned leads
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'SALES', 'VIEWER')")
    public ResponseEntity<List<Lead>> getAllLeads(Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();

        List<Lead> leads;
        switch (currentUser.getRole().toString()) {
            case "ADMIN":
            case "MANAGER":
                leads = leadRepository.findAll();
                break;
            case "SALES":
                leads = leadRepository.findByAssignedToOrCreatedBy(currentUser);
                break;
            default:
                leads = List.of();
        }

        return ResponseEntity.ok(leads);
    }

    /**
     * Search leads by name, company, or email
     */
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'SALES', 'VIEWER')")
    public ResponseEntity<List<Lead>> searchLeads(@RequestParam String query, Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();

        List<Lead> leads = leadRepository.searchLeads(query);

        // Filter by role permissions
        if (currentUser.getRole().toString().equals("SALES")) {
            leads = leads.stream()
                    .filter(l -> l.getAssignedTo().equals(currentUser) || l.getCreatedBy().equals(currentUser))
                    .toList();
        }

        return ResponseEntity.ok(leads);
    }

    /**
     * Get lead by ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'SALES', 'VIEWER')")
    public ResponseEntity<?> getLeadById(@PathVariable Long id, Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        Optional<Lead> lead = leadRepository.findById(id);

        if (lead.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Lead not found");
        }

        Lead leadData = lead.get();

        // Check permissions
        if (currentUser.getRole().toString().equals("SALES")) {
            if (!leadData.getAssignedTo().equals(currentUser) && !leadData.getCreatedBy().equals(currentUser)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You don't have permission to view this lead");
            }
        }

        return ResponseEntity.ok(leadData);
    }

    /**
     * Create new lead
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'SALES')")
    public ResponseEntity<?> createLead(@RequestBody Lead lead, Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();

            // Validate required fields
            if (lead.getFirstName() == null || lead.getFirstName().isEmpty()) {
                return ResponseEntity.badRequest().body("First name is required");
            }
            if (lead.getEmail() == null || lead.getEmail().isEmpty()) {
                return ResponseEntity.badRequest().body("Email is required");
            }

            // Set defaults
            if (lead.getStatus() == null) {
                lead.setStatus(Lead.Status.NEW);
            }
            if (lead.getCreatedBy() == null) {
                lead.setCreatedBy(currentUser);
            }
            if (lead.getAssignedTo() == null) {
                lead.setAssignedTo(currentUser);
            }

            Lead savedLead = leadRepository.save(lead);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedLead);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error creating lead: " + e.getMessage());
        }
    }

    /**
     * Update lead
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'SALES')")
    public ResponseEntity<?> updateLead(@PathVariable Long id, @RequestBody Lead updatedLead, Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            Optional<Lead> existingLead = leadRepository.findById(id);

            if (existingLead.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Lead not found");
            }

            Lead lead = existingLead.get();

            // Check permissions
            if (currentUser.getRole().toString().equals("SALES")) {
                if (!lead.getAssignedTo().equals(currentUser) && !lead.getCreatedBy().equals(currentUser)) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You don't have permission to update this lead");
                }
            }

            // Update fields
            if (updatedLead.getFirstName() != null) lead.setFirstName(updatedLead.getFirstName());
            if (updatedLead.getLastName() != null) lead.setLastName(updatedLead.getLastName());
            if (updatedLead.getEmail() != null) lead.setEmail(updatedLead.getEmail());
            if (updatedLead.getPhoneNumber() != null) lead.setPhoneNumber(updatedLead.getPhoneNumber());
            if (updatedLead.getCompanyName() != null) lead.setCompanyName(updatedLead.getCompanyName());
            if (updatedLead.getStatus() != null) lead.setStatus(updatedLead.getStatus());
            if (updatedLead.getDealValue() != null) lead.setDealValue(updatedLead.getDealValue());
            if (updatedLead.getFollowUpDate() != null) lead.setFollowUpDate(updatedLead.getFollowUpDate());
            if (updatedLead.getNotes() != null) lead.setNotes(updatedLead.getNotes());

            // Allow manager to reassign leads
            if ((currentUser.getRole().toString().equals("MANAGER") || currentUser.getRole().toString().equals("ADMIN")) 
                    && updatedLead.getAssignedTo() != null) {
                lead.setAssignedTo(updatedLead.getAssignedTo());
            }

            Lead savedLead = leadRepository.save(lead);
            return ResponseEntity.ok(savedLead);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error updating lead: " + e.getMessage());
        }
    }

    /**
     * Delete lead
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> deleteLead(@PathVariable Long id, Authentication authentication) {
        try {
            Optional<Lead> lead = leadRepository.findById(id);

            if (lead.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Lead not found");
            }

            leadRepository.deleteById(id);
            return ResponseEntity.ok("Lead deleted successfully");

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error deleting lead: " + e.getMessage());
        }
    }

    /**
     * Get leads by status
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'SALES', 'VIEWER')")
    public ResponseEntity<?> getLeadsByStatus(@PathVariable String status, Authentication authentication) {
        try {
            Lead.Status leadStatus = Lead.Status.valueOf(status.toUpperCase());
            User currentUser = (User) authentication.getPrincipal();

            List<Lead> leads = leadRepository.findByStatus(leadStatus);

            // Filter by permissions
            if (currentUser.getRole().toString().equals("SALES")) {
                leads = leads.stream()
                        .filter(l -> l.getAssignedTo().equals(currentUser) || l.getCreatedBy().equals(currentUser))
                        .toList();
            }

            return ResponseEntity.ok(leads);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid status: " + e.getMessage());
        }
    }

    /**
     * Get leads assigned to specific user
     */
    @GetMapping("/assigned-to/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> getLeadsAssignedTo(@PathVariable Long userId) {
        try {
            Optional<User> user = userRepository.findById(userId);

            if (user.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
            }

            List<Lead> leads = leadRepository.findByAssignedTo(user.get());
            return ResponseEntity.ok(leads);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    /**
     * Assign lead to user
     */
    @PutMapping("/{id}/assign/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<?> assignLead(@PathVariable Long id, @PathVariable Long userId) {
        try {
            Optional<Lead> lead = leadRepository.findById(id);
            Optional<User> user = userRepository.findById(userId);

            if (lead.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Lead not found");
            }
            if (user.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
            }

            lead.get().setAssignedTo(user.get());
            Lead savedLead = leadRepository.save(lead.get());

            return ResponseEntity.ok(savedLead);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error assigning lead: " + e.getMessage());
        }
    }

    /**
     * Get leads with upcoming follow-up
     */
    @GetMapping("/follow-up/upcoming")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'SALES')")
    public ResponseEntity<List<Lead>> getUpcomingFollowUps(Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();

        List<Lead> leads = leadRepository.findLeadsWithUpcomingFollowUp();

        // Filter by permissions
        if (currentUser.getRole().toString().equals("SALES")) {
            leads = leads.stream()
                    .filter(l -> l.getAssignedTo().equals(currentUser))
                    .toList();
        }

        return ResponseEntity.ok(leads);
    }
}
