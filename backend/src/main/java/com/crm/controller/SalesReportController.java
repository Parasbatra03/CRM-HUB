package com.crm.controller;

import com.crm.model.SalesReport;
import com.crm.service.SalesReportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/reports")
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8080", "file://*"})
public class SalesReportController {

    @Autowired
    private SalesReportService salesReportService;

    @PostMapping("/generate/{userId}")
    @PreAuthorize("hasRole('SALES') or hasRole('MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<SalesReport> generateDailyReport(
            @PathVariable Long userId,
            @RequestParam(required = false) String remarks) {
        SalesReport report = salesReportService.generateDailyReport(userId, remarks);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/{reportId}")
    @PreAuthorize("hasRole('SALES') or hasRole('MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<SalesReport> getReport(@PathVariable Long reportId) {
        SalesReport report = salesReportService.getReportById(reportId);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('SALES') or hasRole('MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<List<SalesReport>> getUserReports(@PathVariable Long userId) {
        List<SalesReport> reports = salesReportService.getUserReports(userId);
        return ResponseEntity.ok(reports);
    }

    @GetMapping("/user/{userId}/range")
    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<List<SalesReport>> getUserReportsByRange(
            @PathVariable Long userId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        List<SalesReport> reports = salesReportService.getDateRangeReports(userId, startDate, endDate);
        return ResponseEntity.ok(reports);
    }

    @GetMapping("/today")
    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<List<SalesReport>> getTodayReports() {
        List<SalesReport> reports = salesReportService.getTodayReports();
        return ResponseEntity.ok(reports);
    }

    @GetMapping("/top-performers")
    @PreAuthorize("hasRole('MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<List<SalesReport>> getTopPerformers(
            @RequestParam(required = false) LocalDate date) {
        LocalDate reportDate = date != null ? date : LocalDate.now();
        List<SalesReport> reports = salesReportService.getTopPerformers(reportDate);
        return ResponseEntity.ok(reports);
    }

    @GetMapping("/user/{userId}/today")
    @PreAuthorize("hasRole('SALES') or hasRole('MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<SalesReport> getTodayReport(@PathVariable Long userId) {
        SalesReport report = salesReportService.getTodayReport(userId);
        return ResponseEntity.ok(report);
    }

    @PutMapping("/{reportId}/remarks")
    @PreAuthorize("hasRole('SALES') or hasRole('MANAGER') or hasRole('ADMIN')")
    public ResponseEntity<SalesReport> updateReportRemarks(
            @PathVariable Long reportId,
            @RequestParam String remarks) {
        SalesReport report = salesReportService.updateReportRemarks(reportId, remarks);
        return ResponseEntity.ok(report);
    }
}
