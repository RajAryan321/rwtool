package com.scgbs.rwtool.controller;

import com.scgbs.rwtool.model.Report;
import com.scgbs.rwtool.repository.ReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reports")
@CrossOrigin(origins = "http://localhost:3000")
public class ReportController {

    @Autowired
    private ReportRepository reportRepository;

    @GetMapping
    public ResponseEntity<List<Report>> getAllReports() {
        return ResponseEntity.ok(reportRepository.findAll());
    }

    @GetMapping("/pending")
    public ResponseEntity<List<Report>> getPendingReports() {
        return ResponseEntity.ok(reportRepository.findByStatus("Pending"));
    }

    @GetMapping("/search")
    public ResponseEntity<List<Report>> searchReports(@RequestParam String q) {
        return ResponseEntity.ok(reportRepository.findByNameContainingIgnoreCase(q));
    }

    @PostMapping("/{id}/sync")
    public ResponseEntity<?> syncReport(@PathVariable Long id) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Report not found"));

        report.setStatus("Synced");
        reportRepository.save(report);

        return ResponseEntity.ok("Report synced successfully");
    }
}
