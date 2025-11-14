package com.safecryptostocks.backend.controller;

import com.safecryptostocks.backend.model.User;
import com.safecryptostocks.backend.repository.UserRepository;
import com.safecryptostocks.backend.security.TokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "http://localhost:3000")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TokenUtil tokenUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ✅ SIGNUP: Register new user with encrypted password
    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@RequestBody User user) {
        try {
            // Check if email already exists
            if (userRepository.existsByEmail(user.getEmail())) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("Email already registered. Please login instead.");
            }

            // ✅ Hash password before saving
            user.setPassword(passwordEncoder.encode(user.getPassword()));

            // Set default account status if needed
            if (user.getAccountStatus() == null) {
                user.setAccountStatus("ACTIVE");
            }

            userRepository.save(user);
            return ResponseEntity.ok("User registered successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Server error. Please check backend connection.");
        }
    }

    // ✅ LOGIN: Verify email/password and generate JWT
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody User loginRequest) {
        try {
            Optional<User> optionalUser = userRepository.findByEmail(loginRequest.getEmail());

            if (optionalUser.isEmpty()) {
                System.out.println("❌ Email not found: " + loginRequest.getEmail());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Invalid email or password.");
            }

            User user = optionalUser.get();
            System.out.println("✅ Found user: " + user.getEmail());

            // ✅ Compare encrypted password
            boolean passwordMatches = passwordEncoder.matches(loginRequest.getPassword(), user.getPassword());
            System.out.println("Password match result: " + passwordMatches);

            if (!passwordMatches) {
                System.out.println("❌ Password mismatch for " + user.getEmail());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("Invalid email or password.");
            }

            // ✅ Generate JWT token
            String token = tokenUtil.generateToken(user.getEmail());
            System.out.println("✅ Token generated for: " + user.getEmail());

            return ResponseEntity.ok(new AuthResponse("Login successful!", token));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Server error during login.");
        }
    }

    // ✅ PROFILE: Get user info using JWT token
    @GetMapping("/profile")
    public ResponseEntity<?> getUserProfile(@RequestHeader("Authorization") String tokenHeader) {
        try {
            String token = tokenHeader.replace("Bearer ", "").trim();
            String email = tokenUtil.extractEmail(token);

            Optional<User> optionalUser = userRepository.findByEmail(email);
            if (optionalUser.isEmpty()) {
                return ResponseEntity.status(404).body("User not found");
            }

            User user = optionalUser.get();

            return ResponseEntity.ok(new UserProfileResponse(
                    user.getName(),
                    user.getEmail(),
                    user.getPhoneNumber(),
                    user.getAddress(),
                    user.getAccountStatus()
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(401).body("Invalid or expired token");
        }
    }

    // ✅ Inner classes for structured responses
    public static class AuthResponse {
        public String message;
        public String token;

        public AuthResponse(String message, String token) {
            this.message = message;
            this.token = token;
        }
    }

    public static class UserProfileResponse {
        public String name;
        public String email;
        public String phoneNumber;
        public String address;
        public String accountStatus;

        public UserProfileResponse(String name, String email, String phoneNumber, String address, String accountStatus) {
            this.name = name;
            this.email = email;
            this.phoneNumber = phoneNumber;
            this.address = address;
            this.accountStatus = accountStatus;
        }
    }
}
