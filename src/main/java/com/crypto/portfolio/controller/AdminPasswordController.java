/**
 * 
 */
package com.crypto.portfolio.controller;

import java.util.*;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * AdminPasswordController.java
 *
 * @author Deepika Seethareddyhalli Narayanareddy
 * @version 1.0
 */

@RestController
@RequestMapping("/api/users/admin")
@CrossOrigin(origins = "*")
public class AdminPasswordController {

    private final String ADMIN_USERNAME = "admin";
    private final String ADMIN_PASSWORD = "admin123"; // Store securely in real apps

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        String password = credentials.get("password");

        if (ADMIN_USERNAME.equals(username) && ADMIN_PASSWORD.equals(password)) {
            // Respond with a basic admin ID and message
            return ResponseEntity.ok(Map.of("id", 1, "message", "Admin login successful"));
        } else {
            return ResponseEntity.status(401).body("Invalid credentials");
        }
    }
}

