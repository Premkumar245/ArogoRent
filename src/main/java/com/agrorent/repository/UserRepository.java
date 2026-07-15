package com.agrorent.repository;

// ============================================================
//  UserRepository.java  –  User Data Access Layer
//
//  Extends MongoRepository which provides built-in methods:
//    • save(user)        – Insert or update a user
//    • findById(id)      – Find user by MongoDB ID
//    • findAll()         – Get all users
//    • deleteById(id)    – Delete a user
//    • count()           – Count total users
//    • existsById(id)    – Check if a user exists
//
//  We add custom methods for login (email/phone) and
//  duplicate checking during registration.
// ============================================================

import com.agrorent.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// @Repository marks this as a Spring-managed data access component
@Repository
// MongoRepository<User, String>:
//   User   = the document type
//   String = the type of the @Id field
public interface UserRepository extends MongoRepository<User, String> {

    // ── findByEmail() ────────────────────────────────────────
    // Find a user by their email address.
    // Used during login (when user enters email).
    // Returns Optional to safely handle "not found" case.
    Optional<User> findByEmail(String email);

    // ── findByPhone() ────────────────────────────────────────
    // Find a user by their phone number.
    // Used during login (when user enters phone).
    Optional<User> findByPhone(String phone);

    // ── findByEmailOrPhone() ─────────────────────────────────
    // Used during login to find user by EITHER email OR phone.
    // Spring Data MongoDB auto-generates the query from
    // the method name (method name = query definition).
    Optional<User> findByEmailOrPhone(String email, String phone);

    // ── existsByEmail() ──────────────────────────────────────
    // Check if an email is already registered.
    // Returns true if found, false otherwise.
    // Used during registration to prevent duplicates.
    boolean existsByEmail(String email);

    // ── existsByPhone() ──────────────────────────────────────
    // Check if a phone number is already registered.
    boolean existsByPhone(String phone);

    // ── findByRole() ─────────────────────────────────────────
    // Get all users of a specific role.
    // Example: findByRole("Farmer") returns all farmers.
    List<User> findByRole(String role);

    // ── findByDistrict() ─────────────────────────────────────
    // Get all users from a specific Tamil Nadu district.
    List<User> findByDistrict(String district);
}
