package com.agrorent.controller;

// ============================================================
//  AdminController.java  –  Admin REST Controller
//
//  Exposes endpoints:
//    GET    /api/users           – Get all users
//    GET    /api/users/{id}      – Get user by ID
//    DELETE /api/users/{id}      – Delete user and their data
//    GET    /api/admin/stats     – Dashboard statistics
//    POST   /api/admin/seed      – Seed dummy data
// ============================================================

import com.agrorent.model.User;
import com.agrorent.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class AdminController {

    // ── Inject AdminService ───────────────────────────────────
    @Autowired
    private AdminService adminService;

    // ================================================================
    //  GET /api/users
    //  Returns all registered users (Farmers, Owners, Admins).
    //  Used on the Admin panel to list and manage users.
    //  Passwords are stripped from the response.
    // ================================================================
    @GetMapping("/api/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    // ================================================================
    //  GET /api/users/{id}
    //  Returns a single user by their MongoDB ID.
    // ================================================================
    @GetMapping("/api/users/{id}")
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable String id) {

        Map<String, Object> result = adminService.getUserById(id);

        if (!(Boolean) result.get("success")) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(result);
    }

    // ================================================================
    //  DELETE /api/users/{id}
    //  Deletes a user AND all their associated:
    //    • Equipment listings
    //    • Bookings (as farmer)
    //    • Bookings (for their equipment, as owner)
    //
    //  Admin-only operation.
    // ================================================================
    @DeleteMapping("/api/users/{id}")
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable String id) {

        Map<String, Object> result = adminService.deleteUser(id);

        if (!(Boolean) result.get("success")) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(result);
    }

    // ================================================================
    //  GET /api/admin/stats
    //  Returns dashboard statistics for the Admin panel:
    //    • User counts (total, farmers, owners)
    //    • Equipment counts (total, available, unavailable)
    //    • Booking counts (total, pending, confirmed, completed, cancelled)
    //    • Total revenue from completed bookings
    // ================================================================
    @GetMapping("/api/admin/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        return ResponseEntity.ok(adminService.getDashboardStats());
    }

    // ================================================================
    //  POST /api/admin/seed
    //  Seeds the MongoDB database with realistic dummy data:
    //    • 1 Admin account
    //    • 10 Equipment Owners across Tamil Nadu
    //    • 5 Farmer accounts
    //    • 25+ equipment items across 8 districts
    //
    //  Call this ONCE after starting the application for the first time.
    //  Credentials after seeding:
    //    Admin:  admin@agrorent.com / admin123
    //    Owner:  murugan@gmail.com  / owner123
    //    Farmer: rajan@gmail.com    / farmer123
    // ================================================================
    @PostMapping("/api/admin/seed")
    public ResponseEntity<Map<String, Object>> seedData() {
        return ResponseEntity.ok(adminService.seedDummyData());
    }
}
