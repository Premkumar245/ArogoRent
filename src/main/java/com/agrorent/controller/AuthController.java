package com.agrorent.controller;

// ============================================================
//  AuthController.java  –  Authentication REST Controller
//
//  Exposes endpoints:
//    POST /api/auth/register  – Register a new user
//    POST /api/auth/login     – Login with email/phone + password
//    GET  /api/auth/user/{id} – Get user profile by ID
//    PUT  /api/auth/user/{id} – Update user profile
// ============================================================

import com.agrorent.model.User;
import com.agrorent.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// @RestController = @Controller + @ResponseBody
// Automatically serializes return values to JSON.
@RestController
// Base URL prefix for all endpoints in this controller
@RequestMapping("/api/auth")
// @CrossOrigin allows the frontend (on any origin) to call this API
@CrossOrigin(origins = "*")
public class AuthController {

    // ── Inject AuthService ────────────────────────────────────
    @Autowired
    private AuthService authService;

    // ================================================================
    //  POST /api/auth/register
    //  Registers a new user.
    //
    //  Request Body (JSON):
    //  {
    //    "fullName":  "Rajan Kumar",
    //    "phone":     "9876543210",
    //    "email":     "rajan@gmail.com",
    //    "password":  "rajan123",
    //    "role":      "Farmer",
    //    "district":  "Coimbatore",
    //    "village":   "Pollachi"
    //  }
    //
    //  Response: { "success": true, "message": "...", "user": {...} }
    // ================================================================
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody User user) {

        // Delegate all business logic to AuthService
        Map<String, Object> result = authService.register(user);

        // If registration failed, return HTTP 400 Bad Request
        if (!(Boolean) result.get("success")) {
            return ResponseEntity.badRequest().body(result);
        }

        // Return HTTP 200 OK on success
        return ResponseEntity.ok(result);
    }

    // ================================================================
    //  POST /api/auth/login
    //  Logs in a user using email OR phone + password + role.
    //
    //  Request Body (JSON):
    //  {
    //    "loginId":  "rajan@gmail.com"  OR  "9876543210",
    //    "password": "rajan123",
    //    "role":     "Farmer"
    //  }
    //
    //  Response: { "success": true, "message": "...", "user": {...} }
    // ================================================================
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> loginRequest) {

        // Extract loginId, password, and role from the request body
        String loginId = loginRequest.get("loginId");
        String password = loginRequest.get("password");
        String role = loginRequest.get("role");

        // Delegate to AuthService for authentication
        Map<String, Object> result = authService.login(loginId, password, role);

        // Return HTTP 401 Unauthorized on login failure
        if (!(Boolean) result.get("success")) {
            return ResponseEntity.status(401).body(result);
        }

        return ResponseEntity.ok(result);
    }

    // ================================================================
    //  GET /api/auth/user/{id}
    //  Returns the profile of a user by their MongoDB ID.
    //  Used in the profile/dashboard page.
    // ================================================================
    @GetMapping("/user/{id}")
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable String id) {

        Map<String, Object> result = authService.getUserById(id);

        if (!(Boolean) result.get("success")) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(result);
    }

    // ================================================================
    //  PUT /api/auth/user/{id}
    //  Updates the profile of a user.
    //
    //  Request Body (JSON) – only send fields you want to update:
    //  {
    //    "fullName": "New Name",
    //    "district": "Madurai",
    //    "village":  "Melur"
    //  }
    // ================================================================
    @PutMapping("/user/{id}")
    public ResponseEntity<Map<String, Object>> updateProfile(
            @PathVariable String id,
            @RequestBody User updatedUser) {

        Map<String, Object> result = authService.updateProfile(id, updatedUser);

        if (!(Boolean) result.get("success")) {
            return ResponseEntity.badRequest().body(result);
        }

        return ResponseEntity.ok(result);
    }
}
