package com.scgbs.rwtool.controller;

import com.scgbs.rwtool.model.Bookmark;
import com.scgbs.rwtool.model.Report;
import com.scgbs.rwtool.model.User;
import com.scgbs.rwtool.repository.BookmarkRepository;
import com.scgbs.rwtool.repository.ReportRepository;
import com.scgbs.rwtool.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/bookmarks")
@CrossOrigin(origins = "http://localhost:3000")
public class BookmarkController {

    @Autowired
    private BookmarkRepository bookmarkRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ReportRepository reportRepository;

    // Get all bookmarks for a user
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserBookmarks(@PathVariable Long userId) {
        List<Bookmark> bookmarks = bookmarkRepository.findByUserId(userId);

        List<Map<String, Object>> response = bookmarks.stream()
                .map(bookmark -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", bookmark.getId());
                    map.put("reportId", bookmark.getReport().getId());
                    map.put("reportName", bookmark.getReport().getName());
                    map.put("groupName", bookmark.getReport().getGroup() != null ?
                            bookmark.getReport().getGroup().getName() : "N/A");
                    map.put("date", bookmark.getReport().getDate());
                    map.put("createdAt", bookmark.getCreatedAt());
                    return map;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    // Add bookmark
    @PostMapping
    public ResponseEntity<?> addBookmark(@RequestParam Long userId,
                                         @RequestParam Long reportId) {
        // Check if already bookmarked
        if (bookmarkRepository.findByUserIdAndReportId(userId, reportId).isPresent()) {
            return ResponseEntity.badRequest().body("Report already bookmarked");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Report not found"));

        Bookmark bookmark = new Bookmark();
        bookmark.setUser(user);
        bookmark.setReport(report);

        Bookmark saved = bookmarkRepository.save(bookmark);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Bookmark added successfully");
        response.put("bookmarkId", saved.getId());

        return ResponseEntity.ok(response);
    }

    // Remove bookmark
    @DeleteMapping
    @Transactional
    public ResponseEntity<?> removeBookmark(@RequestParam Long userId,
                                            @RequestParam Long reportId) {
        bookmarkRepository.deleteByUserIdAndReportId(userId, reportId);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Bookmark removed successfully");

        return ResponseEntity.ok(response);
    }

    // Check if report is bookmarked
    @GetMapping("/check")
    public ResponseEntity<?> checkBookmark(@RequestParam Long userId,
                                           @RequestParam Long reportId) {
        boolean isBookmarked = bookmarkRepository
                .findByUserIdAndReportId(userId, reportId)
                .isPresent();

        Map<String, Boolean> response = new HashMap<>();
        response.put("isBookmarked", isBookmarked);

        return ResponseEntity.ok(response);
    }
}
