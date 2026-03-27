package com.crm.service;

import com.crm.model.Lead;
import com.crm.model.SalesReport;
import com.crm.model.User;
import com.crm.repository.LeadRepository;
import com.crm.repository.SalesReportRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Slf4j
public class SalesReportService {

    @Autowired
    private SalesReportRepository salesReportRepository;

    @Autowired
    private LeadRepository leadRepository;

    @Autowired
    private UserService userService;

    @Transactional
    public SalesReport generateDailyReport(Long userId, String remarks) {
        User user = userService.getUserById(userId);
        LocalDate today = LocalDate.now();

        SalesReport report = salesReportRepository
                .findBySalesPersonAndReportDate(user, today)
                .orElseGet(() -> SalesReport.builder()
                        .salesPerson(user)
                        .reportDate(today)
                        .build());

        // Calculate metrics
        List<Lead> userLeads = leadRepository.findByAssignedTo(user);

        report.setNewLeads((int) userLeads.stream()
                .filter(l -> l.getStatus() == Lead.Status.NEW).count());
        report.setContactedLeads((int) userLeads.stream()
                .filter(l -> l.getStatus() == Lead.Status.CONTACTED).count());
        report.setQualifiedLeads((int) userLeads.stream()
                .filter(l -> l.getStatus() == Lead.Status.QUALIFIED).count());
        report.setProposalLeads((int) userLeads.stream()
                .filter(l -> l.getStatus() == Lead.Status.PROPOSAL).count());
        report.setClosedLeads((int) userLeads.stream()
                .filter(l -> l.getStatus() == Lead.Status.CLOSED).count());
        report.setLostLeads((int) userLeads.stream()
                .filter(l -> l.getStatus() == Lead.Status.LOST).count());

        // Calculate total values
        report.setTotalDealValue(userLeads.stream()
                .map(Lead::getDealValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        report.setClosedDealValue(userLeads.stream()
                .filter(l -> l.getStatus() == Lead.Status.CLOSED)
                .map(Lead::getDealValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        report.setRemarks(remarks);
        report.calculateMetrics();

        return salesReportRepository.save(report);
    }

    public SalesReport getReportById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Report ID cannot be null");
        }
        return salesReportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Report not found"));
    }

    public List<SalesReport> getUserReports(Long userId) {
        User user = userService.getUserById(userId);
        return salesReportRepository.findBySalesPerson(user);
    }

    public List<SalesReport> getDateRangeReports(Long userId, LocalDate startDate, LocalDate endDate) {
        User user = userService.getUserById(userId);
        return salesReportRepository.findByDateRange(user, startDate, endDate);
    }

    public List<SalesReport> getTodayReports() {
        return salesReportRepository.findByReportDate(LocalDate.now());
    }

    public List<SalesReport> getTopPerformers(LocalDate date) {
        return salesReportRepository.findTopPerformers(date);
    }

    public SalesReport getTodayReport(Long userId) {
        User user = userService.getUserById(userId);
        return salesReportRepository.findBySalesPersonAndReportDate(user, LocalDate.now())
                .orElseThrow(() -> new RuntimeException("No report found for today"));
    }

    @Transactional
    public SalesReport updateReportRemarks(Long reportId, String remarks) {
        SalesReport report = getReportById(reportId);
        report.setRemarks(remarks);
        return salesReportRepository.save(report);
    }
}
