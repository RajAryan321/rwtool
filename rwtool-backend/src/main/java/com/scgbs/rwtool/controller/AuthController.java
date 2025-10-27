package com.scgbs.rwtool.controller;

import com.scgbs.rwtool.dto.LoginRequest;
import com.scgbs.rwtool.dto.LoginResponse;
import com.scgbs.rwtool.model.User;
import com.scgbs.rwtool.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElse(null);

        if (user != null && request.getPassword().equals("123")) {
            LoginResponse response = new LoginResponse();
            response.setEmail(user.getEmail());
            response.setRole(user.getRole().getName());
            response.setToken("mock-jwt-token");
            return ResponseEntity.ok(response);
        }

        return ResponseEntity.status(401).body("Invalid credentials");
    }
}
