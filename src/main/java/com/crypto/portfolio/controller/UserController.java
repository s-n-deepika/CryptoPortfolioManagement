package com.crypto.portfolio.controller;

import com.crypto.portfolio.entity.Portfolio;
import com.crypto.portfolio.entity.User;
import com.crypto.portfolio.repository.UserRepository;
import com.crypto.portfolio.repository.PortfolioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PortfolioRepository portfolioRepository; 

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Email already exists.");
        }
        if (user.getName() == null || user.getName().isEmpty()) {
            return ResponseEntity.badRequest().body("Name is required.");
        }
        userRepository.save(user);
        return ResponseEntity.ok("User registered successfully.");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {
        return userRepository.findByEmailAndPassword(user.getEmail(), user.getPassword()).map(u -> {
            Map<String, Object> response = new HashMap<>();
            response.put("id", u.getUserId());
            response.put("username", u.getName());
            return ResponseEntity.ok(response);
        }).orElseGet(() -> {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Invalid credentials");
            return ResponseEntity.status(401).body(errorResponse);
        });
    }
    
    @GetMapping("/user/{userId}/portfolios")
    public ResponseEntity<?> getUserPortfolios(@PathVariable Long userId) {
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found.");
        }

        List<Portfolio> portfolios = portfolioRepository.findByUser(user.get());
        return ResponseEntity.ok(portfolios);
    }

}
