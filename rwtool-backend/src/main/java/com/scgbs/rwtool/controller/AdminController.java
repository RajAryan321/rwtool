package com.scgbs.rwtool.controller;

import com.scgbs.rwtool.model.AccessRequest;
import com.scgbs.rwtool.model.User;
import com.scgbs.rwtool.repository.AccessRequestRepository;
import com.scgbs.rwtool.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "http://localhost:3000")
public class AdminController {

    @Autowired
    private AccessRequestRepository accessRequestRepository;

    @Autowired
    private UserRepository userRepository;

    // 1. Get all access requests
    @GetMapping("/access-requests")
    public ResponseEntity<List<AccessRequest>> getAllAccessRequests() {
        return ResponseEntity.ok(accessRequestRepository.findAll());
    }

    // 2. Approve an access request
    @PostMapping("/access-requests/{id}/approve")
    public ResponseEntity<?> approveAccessRequest(@PathVariable Long id, @RequestParam(required = false) Long adminId) {
        Optional<AccessRequest> opt = accessRequestRepository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();

        AccessRequest req = opt.get();
        req.setStatus("Approved");
        req.setApprovedBy(adminId == null ? req.getApprovedBy() : new User());
        req.setApprovedAt(java.time.LocalDateTime.now());
        accessRequestRepository.save(req);

        return ResponseEntity.ok("Access request approved");
    }

    // 3. Deny an access request
    @PostMapping("/access-requests/{id}/deny")
    public ResponseEntity<?> denyAccessRequest(@PathVariable Long id, @RequestParam(required = false) Long adminId) {
        Optional<AccessRequest> opt = accessRequestRepository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();

        AccessRequest req = opt.get();
        req.setStatus("Denied");
        req.setApprovedBy(adminId == null ? req.getApprovedBy() : new User());
        req.setApprovedAt(java.time.LocalDateTime.now());
        accessRequestRepository.save(req);

        return ResponseEntity.ok("Access request denied");
    }

    // 4. Get all users
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    // 5. Deactivate a user
    @PostMapping("/users/{id}/deactivate")
    public ResponseEntity<?> deactivateUser(@PathVariable Long id) {
        Optional<User> opt = userRepository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();

        User user = opt.get();
        user.setIsActive(false);
        userRepository.save(user);
        return ResponseEntity.ok("User deactivated");
    }
}
