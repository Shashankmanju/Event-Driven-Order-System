package com.example.api_gateway.security.controller;

import com.example.api_gateway.security.dto.JwtResponse;
import com.example.api_gateway.security.dto.LoginRequest;
import com.example.api_gateway.security.dto.SignupRequest;
import com.example.api_gateway.security.entity.User;
import com.example.api_gateway.security.repository.UserRepository;
import com.example.api_gateway.security.util.JWTUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;
import java.util.Set;

/**
 * Authentication Controller - handles signup and login
 *
 * ENDPOINTS:
 * 1. POST /auth/signup - Register new user
 * 2. POST /auth/login - Login and get JWT token
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JWTUtil jwtUtil;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, JWTUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    /**
     * SIGNUP - Register new user
     *
     * ROLE ASSIGNMENT LOGIC:
     * - If username is "adminddd" → Automatically assign ADMIN role
     * - All other users → Automatically assign USER role
     *
     * Request body: {"username":"john","email":"john@example.com","password":"john123"}
     * No need to specify role - it's assigned automatically!
     */
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {
        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            return ResponseEntity.badRequest().body("Username already exists");
        }

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest().body("Email already exists");
        }

        // Auto-assign role based on username
        String assignedRole;
        if ("adminddd".equals(request.getUsername())) {
            assignedRole = "ADMIN";
        } else {
            assignedRole = "USER";
        }

        // Create new user with encrypted password
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword())) // Encrypt password
                .roles(Set.of(assignedRole)) // Auto-assigned based on username
                .enabled(true)
                .build();

        userRepository.save(user);
        return ResponseEntity.ok("User registered successfully with role: " + assignedRole);
    }

    /**
     * LOGIN - Authenticate user and return JWT token
     * Request body: {"username":"john","password":"john123"}
     * Response: {"token":"eyJhbGc...","username":"john","role":"ROLE_USER"}
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        // Find user by username
        Optional<User> userOpt = userRepository.findByUsername(request.getUsername());

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body("Invalid username or password");
        }

        User user = userOpt.get();

        // Check if password matches
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(401).body("Invalid username or password");
        }

        // Generate JWT token with user info
        String role = "ROLE_" + user.getRoles().iterator().next(); // Add ROLE_ prefix
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), role);

        // Return token to client
        return ResponseEntity.ok(new JwtResponse(token, user.getUsername(), role));
    }
}

