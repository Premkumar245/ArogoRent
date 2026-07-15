package com.agrorent.controller;

// ============================================================
//  BookingController.java  –  Booking REST Controller
//
//  Exposes endpoints:
//    GET    /api/bookings              – Get all bookings (Admin)
//    GET    /api/bookings/{id}         – Get booking by ID
//    GET    /api/bookings/farmer/{id}  – Get farmer's bookings
//    GET    /api/bookings/owner/{id}   – Get owner's bookings
//    POST   /api/bookings              – Create a new booking
//    PUT    /api/bookings/{id}         – Update booking status
//    DELETE /api/bookings/{id}         – Cancel/delete booking
// ============================================================

import com.agrorent.model.Booking;
import com.agrorent.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
public class BookingController {

    // ── Inject BookingService ─────────────────────────────────
    @Autowired
    private BookingService bookingService;

    // ================================================================
    //  GET /api/bookings
    //  Returns all bookings. Used by Admin.
    //  Optional filter: ?farmerId=xxx OR ?ownerId=xxx
    // ================================================================
    @GetMapping
    public ResponseEntity<List<Booking>> getAllBookings(
            @RequestParam(required = false) String farmerId,
            @RequestParam(required = false) String ownerId) {

        // Filter by farmer if farmerId is provided
        if (farmerId != null && !farmerId.trim().isEmpty()) {
            return ResponseEntity.ok(bookingService.getBookingsByFarmer(farmerId));
        }

        // Filter by owner if ownerId is provided
        if (ownerId != null && !ownerId.trim().isEmpty()) {
            return ResponseEntity.ok(bookingService.getBookingsByOwner(ownerId));
        }

        // No filter – return all bookings
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

    // ================================================================
    //  GET /api/bookings/{id}
    //  Returns a single booking by its MongoDB ID.
    // ================================================================
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getBookingById(@PathVariable String id) {

        Map<String, Object> result = bookingService.getBookingById(id);

        if (!(Boolean) result.get("success")) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(result);
    }

    // ================================================================
    //  GET /api/bookings/farmer/{farmerId}
    //  Returns all bookings made by a specific farmer.
    //  Used on the Farmer's "My Bookings" page.
    // ================================================================
    @GetMapping("/farmer/{farmerId}")
    public ResponseEntity<List<Booking>> getBookingsByFarmer(@PathVariable String farmerId) {
        return ResponseEntity.ok(bookingService.getBookingsByFarmer(farmerId));
    }

    // ================================================================
    //  GET /api/bookings/owner/{ownerId}
    //  Returns all bookings for an owner's equipment.
    //  Used on the Equipment Owner's dashboard.
    // ================================================================
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<Booking>> getBookingsByOwner(@PathVariable String ownerId) {
        return ResponseEntity.ok(bookingService.getBookingsByOwner(ownerId));
    }

    // ================================================================
    //  POST /api/bookings
    //  Creates a new booking request.
    //
    //  Request Body (JSON):
    //  {
    //    "equipmentId": "<equipment-mongodb-id>",
    //    "farmerId":    "<farmer-mongodb-id>",
    //    "bookingDate": "2025-02-10",
    //    "returnDate":  "2025-02-15"
    //  }
    //
    //  The service will auto-fill: equipmentName, farmerName,
    //  farmerPhone, ownerId, totalAmount, status, paymentStatus.
    // ================================================================
    @PostMapping
    public ResponseEntity<Map<String, Object>> createBooking(@RequestBody Booking booking) {

        Map<String, Object> result = bookingService.createBooking(booking);

        if (!(Boolean) result.get("success")) {
            return ResponseEntity.badRequest().body(result);
        }

        // Return HTTP 201 Created
        return ResponseEntity.status(201).body(result);
    }

    // ================================================================
    //  PUT /api/bookings/{id}
    //  Updates the status of a booking.
    //  Used by:
    //    • Owner → Confirms or Rejects a pending booking
    //    • Admin → Can change any status
    //
    //  Request Body (JSON):
    //  {
    //    "status":        "Confirmed",   (or "Cancelled", "Completed")
    //    "paymentStatus": "Paid"         (or "Pending", "Refunded")
    //  }
    // ================================================================
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateBooking(
            @PathVariable String id,
            @RequestBody Map<String, String> updateRequest) {

        // Extract details from request body
        String status = updateRequest.get("status");
        String paymentStatus = updateRequest.get("paymentStatus");
        String driverName = updateRequest.get("driverName");
        String driverPhone = updateRequest.get("driverPhone");

        Map<String, Object> result = bookingService.updateBookingStatus(id, status, paymentStatus, driverName, driverPhone);

        if (!(Boolean) result.get("success")) {
            return ResponseEntity.badRequest().body(result);
        }

        return ResponseEntity.ok(result);
    }

    // ================================================================
    //  DELETE /api/bookings/{id}
    //  Cancels and deletes a booking.
    //  Also restores the equipment's availability if booking was active.
    // ================================================================
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteBooking(@PathVariable String id) {

        Map<String, Object> result = bookingService.deleteBooking(id);

        if (!(Boolean) result.get("success")) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(result);
    }
}
