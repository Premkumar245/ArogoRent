package com.agrorent.service;

// ============================================================
//  AuthService.java  –  Authentication Service
//
//  Handles:
//    1. User Registration  (POST /api/auth/register)
//    2. User Login         (POST /api/auth/login)
//       – Login with Email OR Phone Number + Password + Role
//
//  No JWT. No Spring Security.
//  Simple plain-text password comparison.
// ============================================================

import com.agrorent.model.User;
import com.agrorent.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class AuthService {

    // ── Inject UserRepository ─────────────────────────────────
    // @Autowired tells Spring to automatically inject the
    // UserRepository bean into this service.
    @Autowired
    private UserRepository userRepository;

    // ================================================================
    //  REGISTER
    //  Registers a new user after validating:
    //    • Email is not already taken
    //    • Phone is not already taken
    //    • All required fields are provided
    //
    //  Returns a Map with:
    //    • "success": true/false
    //    • "message": description of result
    //    • "user":    the saved user (on success)
    // ================================================================
    public Map<String, Object> register(User user) {

        // Create a response map to return to the controller
        Map<String, Object> response = new HashMap<>();

        // ── Validate: email must not be empty ─────────────────
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Email is required.");
            return response;
        }

        // ── Validate: phone must not be empty ─────────────────
        if (user.getPhone() == null || user.getPhone().trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Phone number is required.");
            return response;
        }

        // ── Validate: password must not be empty ──────────────
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Password is required.");
            return response;
        }

        // ── Check: email already registered? ─────────────────
        if (userRepository.existsByEmail(user.getEmail().trim())) {
            response.put("success", false);
            response.put("message", "This email is already registered. Please login.");
            return response;
        }

        // ── Check: phone already registered? ─────────────────
        if (userRepository.existsByPhone(user.getPhone().trim())) {
            response.put("success", false);
            response.put("message", "This phone number is already registered.");
            return response;
        }

        // ── Set default role if not provided ──────────────────
        if (user.getRole() == null || user.getRole().trim().isEmpty()) {
            user.setRole("Farmer");
        }

        // ── Set registration timestamp ────────────────────────
        user.setCreatedAt(LocalDateTime.now());

        // ── Trim all string inputs ────────────────────────────
        user.setEmail(user.getEmail().trim().toLowerCase());
        user.setPhone(user.getPhone().trim());
        user.setFullName(user.getFullName() != null ? user.getFullName().trim() : "");

        // ── Save the user to MongoDB ──────────────────────────
        // userRepository.save() inserts a new document because
        // the id field is null (MongoDB will generate one).
        User savedUser = userRepository.save(user);

        // ── Clear the password before sending back ────────────
        // Never send the password back in the response!
        savedUser.setPassword(null);

        response.put("success", true);
        response.put("message", "Registration successful! Welcome to AgroRent.");
        response.put("user", savedUser);
        return response;
    }

    // ================================================================
    //  LOGIN
    //  Authenticates a user using:
    //    • loginId  = email OR phone number
    //    • password = plain-text password
    //    • role     = expected role ("Farmer", "EquipmentOwner", "Admin")
    //
    //  Returns a Map with:
    //    • "success": true/false
    //    • "message": description
    //    • "user":    the authenticated user (on success, no password)
    // ================================================================
    public Map<String, Object> login(String loginId, String password, String role) {

        Map<String, Object> response = new HashMap<>();

        // ── Validate inputs ────────────────────────────────────
        if (loginId == null || loginId.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Please enter your email or phone number.");
            return response;
        }

        if (password == null || password.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Please enter your password.");
            return response;
        }

        // ── Find user by email OR phone ───────────────────────
        // We pass loginId for BOTH email and phone parameters.
        // MongoDB will return the user if either matches.
        String trimmedLoginId = loginId.trim();
        Optional<User> userOptional = userRepository
                .findByEmailOrPhone(trimmedLoginId.toLowerCase(), trimmedLoginId);

        // ── User not found ────────────────────────────────────
        if (userOptional.isEmpty()) {
            response.put("success", false);
            response.put("message", "No account found with this email or phone number.");
            return response;
        }

        User user = userOptional.get();

        // ── Password check ────────────────────────────────────
        if (!user.getPassword().equals(password)) {
            response.put("success", false);
            response.put("message", "Incorrect password. Please try again.");
            return response;
        }

        // ── Role check ────────────────────────────────────────
        // If a role is provided, verify it matches the user's role.
        if (role != null && !role.trim().isEmpty()) {
            if (!user.getRole().equalsIgnoreCase(role.trim())) {
                response.put("success", false);
                response.put("message", "Your account role does not match. You are registered as: " + user.getRole());
                return response;
            }
        }

        // ── Login successful ──────────────────────────────────
        // Remove password from response for security
        user.setPassword(null);

        response.put("success", true);
        response.put("message", "Login successful! Welcome back, " + user.getFullName() + ".");
        response.put("user", user);
        return response;
    }

    // ================================================================
    //  GET USER BY ID
    //  Used to load a user's profile page.
    // ================================================================
    public Map<String, Object> getUserById(String userId) {

        Map<String, Object> response = new HashMap<>();

        Optional<User> userOptional = userRepository.findById(userId);

        if (userOptional.isEmpty()) {
            response.put("success", false);
            response.put("message", "User not found.");
            return response;
        }

        User user = userOptional.get();
        user.setPassword(null); // Never expose password

        response.put("success", true);
        response.put("user", user);
        return response;
    }

    // ================================================================
    //  UPDATE PROFILE
    //  Allows a user to update their name, district, village.
    //  Does NOT allow changing email/phone/role here.
    // ================================================================
    public Map<String, Object> updateProfile(String userId, User updatedData) {

        Map<String, Object> response = new HashMap<>();

        Optional<User> userOptional = userRepository.findById(userId);

        if (userOptional.isEmpty()) {
            response.put("success", false);
            response.put("message", "User not found.");
            return response;
        }

        User existingUser = userOptional.get();

        // Only update allowed fields
        if (updatedData.getFullName() != null) {
            existingUser.setFullName(updatedData.getFullName().trim());
        }
        if (updatedData.getDistrict() != null) {
            existingUser.setDistrict(updatedData.getDistrict().trim());
        }
        if (updatedData.getVillage() != null) {
            existingUser.setVillage(updatedData.getVillage().trim());
        }
        // Allow password update if provided
        if (updatedData.getPassword() != null && !updatedData.getPassword().trim().isEmpty()) {
            existingUser.setPassword(updatedData.getPassword().trim());
        }

        User savedUser = userRepository.save(existingUser);
        savedUser.setPassword(null);

        response.put("success", true);
        response.put("message", "Profile updated successfully.");
        response.put("user", savedUser);
        return response;
    }
}
