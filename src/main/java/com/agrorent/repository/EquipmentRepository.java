package com.agrorent.repository;

// ============================================================
//  EquipmentRepository.java  –  Equipment Data Access Layer
//
//  Provides all database operations for Equipment documents.
//  Built-in methods from MongoRepository:
//    • save(), findById(), findAll(), deleteById(), count()
//
//  Custom methods below support:
//    • Searching equipment by district (location filter)
//    • Searching by category (Tractor, Harvester, etc.)
//    • Finding equipment listed by a specific owner
//    • Filtering by availability
// ============================================================

import com.agrorent.model.Equipment;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EquipmentRepository extends MongoRepository<Equipment, String> {

    // ── findByDistrict() ─────────────────────────────────────
    // Get all equipment in a specific Tamil Nadu district.
    // Farmers will use this to find equipment near them.
    List<Equipment> findByDistrict(String district);

    // ── findByCategory() ─────────────────────────────────────
    // Get all equipment of a specific category.
    // Example: findByCategory("Tractor") returns all tractors.
    List<Equipment> findByCategory(String category);

    // ── findByDistrictAndCategory() ──────────────────────────
    // Combined filter: find equipment in a district
    // that also belongs to a specific category.
    // Spring Data MongoDB generates the query automatically.
    List<Equipment> findByDistrictAndCategory(String district, String category);

    // ── findByOwnerId() ──────────────────────────────────────
    // Get all equipment listed by a specific owner.
    // Equipment Owners use this to manage their listings.
    List<Equipment> findByOwnerId(String ownerId);

    // ── findByAvailability() ─────────────────────────────────
    // Get only available equipment (availability = true)
    // Farmers see only available equipment for booking.
    List<Equipment> findByAvailability(Boolean availability);

    // ── findByDistrictAndAvailability() ──────────────────────
    // Filter available equipment in a specific district.
    List<Equipment> findByDistrictAndAvailability(String district, Boolean availability);

    // ── findByEquipmentNameContainingIgnoreCase() ────────────
    // Search equipment by name (case-insensitive partial match).
    // Example: "trac" matches "John Deere Tractor 5050D"
    List<Equipment> findByEquipmentNameContainingIgnoreCase(String name);

    // ── findByDistrictAndCategoryAndAvailability() ───────────
    // Full filter: district + category + availability
    List<Equipment> findByDistrictAndCategoryAndAvailability(
            String district, String category, Boolean availability);
}
