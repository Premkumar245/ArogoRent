package com.agrorent.repository;

// ============================================================
//  BookingRepository.java  –  Booking Data Access Layer
//
//  Provides all database operations for Booking documents.
//  Custom methods support:
//    • Getting bookings by farmer (booking history)
//    • Getting bookings by owner (revenue tracking)
//    • Getting bookings by equipment (check availability)
//    • Filtering by status (Pending, Confirmed, etc.)
// ============================================================

import com.agrorent.model.Booking;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends MongoRepository<Booking, String> {

    // ── findByFarmerId() ─────────────────────────────────────
    // Get all bookings made by a specific farmer.
    // Farmers use this to view their booking history.
    List<Booking> findByFarmerId(String farmerId);

    // ── findByOwnerId() ──────────────────────────────────────
    // Get all bookings for equipment owned by a specific owner.
    // Equipment Owners use this to see incoming bookings.
    List<Booking> findByOwnerId(String ownerId);

    // ── findByEquipmentId() ──────────────────────────────────
    // Get all bookings for a specific piece of equipment.
    // Used to check if equipment is already booked for dates.
    List<Booking> findByEquipmentId(String equipmentId);

    // ── findByStatus() ───────────────────────────────────────
    // Filter bookings by status.
    // Values: "Pending", "Confirmed", "Completed", "Cancelled"
    List<Booking> findByStatus(String status);

    // ── findByFarmerIdAndStatus() ─────────────────────────────
    // Get a specific farmer's bookings filtered by status.
    // Example: All "Pending" bookings for a farmer.
    List<Booking> findByFarmerIdAndStatus(String farmerId, String status);

    // ── findByOwnerIdAndStatus() ─────────────────────────────
    // Get owner's bookings filtered by status.
    List<Booking> findByOwnerIdAndStatus(String ownerId, String status);
}
