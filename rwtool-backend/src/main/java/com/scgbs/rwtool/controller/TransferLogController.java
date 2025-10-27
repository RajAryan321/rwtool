package com.scgbs.rwtool.controller;

import com.scgbs.rwtool.model.TransferLog;
import com.scgbs.rwtool.repository.TransferLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/transfer-logs")
@CrossOrigin(origins = "http://localhost:3000")
public class TransferLogController {

    @Autowired
    private TransferLogRepository transferLogRepository;

    // 1. Get all transfer logs
    @GetMapping
    public ResponseEntity<List<TransferLog>> getAllTransferLogs() {
        return ResponseEntity.ok(transferLogRepository.findAll());
    }

    // 2. Filter logs by user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TransferLog>> getLogsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(transferLogRepository.findByUserId(userId));
    }

    // 3. Filter logs by report
    @GetMapping("/report/{reportId}")
    public ResponseEntity<List<TransferLog>> getLogsByReport(@PathVariable Long reportId) {
        return ResponseEntity.ok(transferLogRepository.findByReportId(reportId));
    }

    // 4. Filter logs by status
    @GetMapping("/status")
    public ResponseEntity<List<TransferLog>> getLogsByStatus(@RequestParam String status) {
        return ResponseEntity.ok(transferLogRepository.findByStatus(status));
    }
}
