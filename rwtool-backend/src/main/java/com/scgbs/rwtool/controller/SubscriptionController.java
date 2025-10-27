package com.scgbs.rwtool.controller;

import com.scgbs.rwtool.model.Subscription;
import com.scgbs.rwtool.repository.SubscriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/subscriptions")
@CrossOrigin(origins = "http://localhost:3000")
public class SubscriptionController {

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    // Get subscription status for user (for notifications)
    @GetMapping("/status/{userId}")
    public ResponseEntity<?> getSubscriptionStatus(@PathVariable Long userId) {
        List<Subscription> subscriptions = subscriptionRepository.findByUserId(userId);

        List<Map<String, Object>> response = subscriptions.stream()
                .map(sub -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", sub.getId());
                    map.put("groupName", sub.getGroup().getName());
                    map.put("status", sub.getStatus()); // Pending, Approved, Rejected
                    map.put("requestedAt", sub.getRequestedAt());
                    map.put("approvedAt", sub.getApprovedAt());
                    return map;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    // Get pending subscription requests count (for notification badge)
    @GetMapping("/pending-count/{userId}")
    public ResponseEntity<?> getPendingCount(@PathVariable Long userId) {
        List<Subscription> pendingSubscriptions = subscriptionRepository
                .findByUserIdAndStatus(userId, "Pending");

        Map<String, Object> response = new HashMap<>();
        response.put("count", pendingSubscriptions.size());
        response.put("hasPending", !pendingSubscriptions.isEmpty());

        return ResponseEntity.ok(response);
    }

    // Get approved/denied notifications (recent updates)
    @GetMapping("/notifications/{userId}")
    public ResponseEntity<?> getNotifications(@PathVariable Long userId) {
        List<Subscription> subscriptions = subscriptionRepository.findByUserId(userId);

        // Filter recently approved or denied
        List<Map<String, Object>> notifications = subscriptions.stream()
                .filter(sub -> "Approved".equals(sub.getStatus()) || "Rejected".equals(sub.getStatus()))
                .map(sub -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", sub.getId());
                    map.put("groupName", sub.getGroup().getName());
                    map.put("status", sub.getStatus());
                    map.put("message", sub.getStatus().equals("Approved")
                            ? "Your request to " + sub.getGroup().getName() + " has been approved!"
                            : "Your request to " + sub.getGroup().getName() + " has been denied.");
                    map.put("timestamp", sub.getApprovedAt() != null ?
                            sub.getApprovedAt() : sub.getRequestedAt());
                    return map;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(notifications);
    }
}
