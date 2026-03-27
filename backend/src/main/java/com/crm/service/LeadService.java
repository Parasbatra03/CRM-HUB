package com.crm.service;

import com.crm.model.Lead;
import com.crm.model.User;
import com.crm.repository.LeadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class LeadService {

    @Autowired
    private LeadRepository leadRepository;

    /**
     * Create a new lead
     */
    public Lead createLead(Lead lead, User createdBy) {
        lead.setCreatedBy(createdBy);
        if (lead.getStatus() == null) {
            lead.setStatus(Lead.Status.NEW);
        }
        if (lead.getAssignedTo() == null) {
            lead.setAssignedTo(createdBy);
        }
        return leadRepository.save(lead);
    }

    /**
     * Update existing lead
     */
    public Optional<Lead> updateLead(Long id, Lead updatedLead) {
        Optional<Lead> existingLead = leadRepository.findById(id);
        if (existingLead.isPresent()) {
            Lead lead = existingLead.get();
            
            if (updatedLead.getFirstName() != null) lead.setFirstName(updatedLead.getFirstName());
            if (updatedLead.getLastName() != null) lead.setLastName(updatedLead.getLastName());
            if (updatedLead.getEmail() != null) lead.setEmail(updatedLead.getEmail());
            if (updatedLead.getPhoneNumber() != null) lead.setPhoneNumber(updatedLead.getPhoneNumber());
            if (updatedLead.getCompanyName() != null) lead.setCompanyName(updatedLead.getCompanyName());
            if (updatedLead.getStatus() != null) lead.setStatus(updatedLead.getStatus());
            if (updatedLead.getDealValue() != null) lead.setDealValue(updatedLead.getDealValue());
            if (updatedLead.getFollowUpDate() != null) lead.setFollowUpDate(updatedLead.getFollowUpDate());
            if (updatedLead.getNotes() != null) lead.setNotes(updatedLead.getNotes());
            if (updatedLead.getAssignedTo() != null) lead.setAssignedTo(updatedLead.getAssignedTo());
            
            return Optional.of(leadRepository.save(lead));
        }
        return Optional.empty();
    }

    /**
     * Get lead by ID
     */
    public Optional<Lead> getLeadById(Long id) {
        return leadRepository.findById(id);
    }

    /**
     * Get all leads
     */
    public List<Lead> getAllLeads() {
        return leadRepository.findAll();
    }

    /**
     * Delete lead
     */
    public boolean deleteLead(Long id) {
        if (leadRepository.existsById(id)) {
            leadRepository.deleteById(id);
            return true;
        }
        return false;
    }

    /**
     * Get leads by status
     */
    public List<Lead> getLeadsByStatus(Lead.Status status) {
        return leadRepository.findByStatus(status);
    }

    /**
     * Get leads assigned to a user
     */
    public List<Lead> getLeadsAssignedToUser(User user) {
        return leadRepository.findByAssignedTo(user);
    }

    /**
     * Get leads created by a user
     */
    public List<Lead> getLeadsCreatedByUser(User user) {
        return leadRepository.findByCreatedBy(user);
    }

    /**
     * Search leads by name, company, or email
     */
    public List<Lead> searchLeads(String query) {
        return leadRepository.searchLeads(query);
    }

    /**
     * Get leads with upcoming follow-up dates
     */
    public List<Lead> getUpcomingFollowUps() {
        return leadRepository.findLeadsWithUpcomingFollowUp();
    }

    /**
     * Count leads by status
     */
    public List<Object[]> countLeadsByStatus() {
        return leadRepository.countLeadsByStatus();
    }

    /**
     * Get total deal value for closed leads
     */
    public Double getTotalClosedDealValue() {
        return leadRepository.sumClosedDealValue();
    }

    /**
     * Get average deal value
     */
    public Double getAverageDealValue() {
        return leadRepository.getAverageDealValue();
    }

    /**
     * Get conversion rate (closed deals / total leads)
     */
    public Double getConversionRate() {
        long totalLeads = leadRepository.count();
        if (totalLeads == 0) return 0.0;
        
        long closedLeads = leadRepository.countByStatus(Lead.Status.CLOSED);
        return (double) closedLeads / totalLeads * 100;
    }

    /**
     * Assign lead to user
     */
    public Optional<Lead> assignLead(Long leadId, User assignee) {
        Optional<Lead> lead = leadRepository.findById(leadId);
        if (lead.isPresent()) {
            lead.get().setAssignedTo(assignee);
            return Optional.of(leadRepository.save(lead.get()));
        }
        return Optional.empty();
    }

    /**
     * Update lead status
     */
    public Optional<Lead> updateLeadStatus(Long leadId, Lead.Status newStatus) {
        Optional<Lead> lead = leadRepository.findById(leadId);
        if (lead.isPresent()) {
            lead.get().setStatus(newStatus);
            return Optional.of(leadRepository.save(lead.get()));
        }
        return Optional.empty();
    }

    /**
     * Get leads with potential (not closed or lost)
     */
    public List<Lead> getLeadsWithPotential() {
        List<Lead> allLeads = leadRepository.findAll();
        return allLeads.stream()
                .filter(lead -> lead.getStatus() != Lead.Status.CLOSED && lead.getStatus() != Lead.Status.LOST)
                .toList();
    }

    /**
     * Get recently updated leads
     */
    public List<Lead> getRecentlyUpdatedLeads(int limit) {
        // Sort by modification date and return top limit leads
        List<Lead> allLeads = leadRepository.findAll();
        return allLeads.stream()
                .sorted((a, b) -> b.getUpdatedAt().compareTo(a.getUpdatedAt()))
                .limit(limit)
                .toList();
    }
}
