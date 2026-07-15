package com.agrorent.service;

// ============================================================
//  BookingService.java  –  Booking Business Logic
//
//  Handles all booking operations:
//    1. Get all bookings (Admin view)
//    2. Get bookings by farmer (Farmer history)
//    3. Get bookings by owner  (Owner dashboard)
//    4. Create a new booking   (Farmer books equipment)
//    5. Update booking status  (Owner confirms/rejects)
//    6. Delete/Cancel booking  (Farmer cancels)
//
//  Also updates equipment availability automatically when
//  a booking is Confirmed or Cancelled.
// ============================================================

import com.agrorent.model.Booking;
import com.agrorent.model.Equipment;
import com.agrorent.model.User;
import com.agrorent.repository.BookingRepository;
import com.agrorent.repository.EquipmentRepository;
import com.agrorent.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class BookingService {

    // ── Inject all required repositories ─────────────────────
    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EquipmentService equipmentService;

    // ================================================================
    //  GET ALL BOOKINGS  (Admin use)
    // ================================================================
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    // ================================================================
    //  GET BOOKINGS BY FARMER
    //  Returns all bookings made by a specific farmer.
    //  Used for "My Bookings" / Booking History page.
    // ================================================================
    public List<Booking> getBookingsByFarmer(String farmerId) {
        return bookingRepository.findByFarmerId(farmerId);
    }

    // ================================================================
    //  GET BOOKINGS BY OWNER
    //  Returns all bookings for an equipment owner's equipment.
    //  Used in the Equipment Owner dashboard.
    // ================================================================
    public List<Booking> getBookingsByOwner(String ownerId) {
        return bookingRepository.findByOwnerId(ownerId);
    }

    // ================================================================
    //  CREATE BOOKING
    //  A Farmer selects equipment and booking dates → saves to DB.
    //
    //  Process:
    //    1. Validate equipment exists and is available
    //    2. Validate booking dates (returnDate > bookingDate)
    //    3. Calculate total amount
    //    4. Populate booking details from farmer/equipment records
    //    5. Set initial status to "Pending"
    //    6. Save booking to MongoDB
    //    7. Mark equipment as unavailable
    // ================================================================
    public Map<String, Object> createBooking(Booking booking) {

        Map<String, Object> response = new HashMap<>();

        // ── Validate: equipment ID must be provided ───────────
        if (booking.getEquipmentId() == null || booking.getEquipmentId().trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Equipment ID is required.");
            return response;
        }

        // ── Validate: farmer ID must be provided ─────────────
        if (booking.getFarmerId() == null || booking.getFarmerId().trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Farmer ID is required.");
            return response;
        }

        // ── Validate: booking details must be provided ──────────
        if (booking.getBookingDate() == null) {
            response.put("success", false);
            response.put("message", "Booking date is required.");
            return response;
        }

        LocalDate today = LocalDate.now();
        if (booking.getBookingDate().isBefore(today)) {
            response.put("success", false);
            response.put("message", "Booking date cannot be in the past.");
            return response;
        }
        if (booking.getBookingDate().isAfter(today.plusDays(10))) {
            response.put("success", false);
            response.put("message", "Booking date must be between today and 10 days in the future.");
            return response;
        }
        if (booking.getBookingTime() == null || booking.getBookingTime().trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Booking time is required.");
            return response;
        }
        if (booking.getEstimatedHours() == null || booking.getEstimatedHours() <= 0) {
            response.put("success", false);
            response.put("message", "Estimated hours must be greater than zero.");
            return response;
        }
        if (booking.getState() == null || booking.getState().trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "State is required.");
            return response;
        }
        if (booking.getDistrict() == null || booking.getDistrict().trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "District is required.");
            return response;
        }
        if (booking.getVillage() == null || booking.getVillage().trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Village is required.");
            return response;
        }
        if (booking.getFullAddress() == null || booking.getFullAddress().trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Full Address is required.");
            return response;
        }

        // ── Fetch the equipment document ──────────────────────
        Optional<Equipment> equipmentOptional = equipmentRepository.findById(booking.getEquipmentId());

        if (equipmentOptional.isEmpty()) {
            response.put("success", false);
            response.put("message", "Equipment not found.");
            return response;
        }

        Equipment equipment = equipmentOptional.get();

        // ── Check equipment availability ──────────────────────
        if (equipment.getAvailability() == null || !equipment.getAvailability()) {
            response.put("success", false);
            response.put("message", "This equipment is currently not available for booking.");
            return response;
        }

        // ── Fetch the farmer document ─────────────────────────
        Optional<User> farmerOptional = userRepository.findById(booking.getFarmerId());

        if (farmerOptional.isEmpty()) {
            response.put("success", false);
            response.put("message", "Farmer account not found.");
            return response;
        }

        User farmer = farmerOptional.get();

        // ── Calculate total amount ────────────────────────────
        double hourlyRate = (equipment.getPricePerHour() != null) ? equipment.getPricePerHour() : (equipment.getPricePerDay() != null ? equipment.getPricePerDay() / 8.0 : 150.0);
        double driverFee = (equipment.getDriverFee() != null) ? equipment.getDriverFee() : 0.0;

        // If it's a moving vehicle (Tractor, Harvester, Power Tiller), or driver was requested
        boolean hasDriver = "Tractor".equalsIgnoreCase(equipment.getCategory())
                || "Harvester".equalsIgnoreCase(equipment.getCategory())
                || "Power Tiller".equalsIgnoreCase(equipment.getCategory())
                || (booking.getDriverName() != null && !booking.getDriverName().trim().isEmpty());

        double totalAmount = booking.getEstimatedHours() * (hourlyRate + (hasDriver ? driverFee : 0.0));

        // ── Populate booking with details ─────────────────────
        // Store names and phone for quick display
        booking.setEquipmentName(equipment.getEquipmentName());
        booking.setFarmerName(farmer.getFullName());
        booking.setFarmerPhone(farmer.getPhone());
        booking.setOwnerId(equipment.getOwnerId());
        booking.setTotalAmount(totalAmount);

        if (hasDriver) {
            booking.setDriverName(equipment.getDriverName() != null && !equipment.getDriverName().trim().isEmpty() ? equipment.getDriverName() : "Owner Assigned Operator");
            booking.setDriverPhone(equipment.getDriverPhone() != null ? equipment.getDriverPhone() : "");
        } else {
            booking.setDriverName(null);
            booking.setDriverPhone(null);
        }

        // ── Set initial statuses ──────────────────────────────
        booking.setStatus("Pending");
        booking.setPaymentStatus("Pending");
        booking.setCreatedAt(LocalDateTime.now());

        // ── Save booking to MongoDB ───────────────────────────
        Booking savedBooking = bookingRepository.save(booking);

        // ── Mark equipment as unavailable ─────────────────────
        // Equipment becomes unavailable once a booking is created.
        // It becomes available again when booking is Cancelled/Completed.
        equipmentService.updateAvailability(booking.getEquipmentId(), false);

        response.put("success", true);
        response.put("message", "Booking request created successfully! Awaiting owner confirmation.");
        response.put("booking", savedBooking);
        return response;
    }

    // ================================================================
    //  UPDATE BOOKING STATUS
    //  Used by:
    //    • Equipment Owner → "Confirmed" or "Cancelled"
    //    • Admin           → Any status change
    //    • System          → "Completed" when return date passes
    //
    //  Booking statuses: "Pending", "Confirmed", "Completed", "Cancelled"
    //  Payment statuses: "Pending", "Paid", "Refunded"
    // ================================================================
    public Map<String, Object> updateBookingStatus(String bookingId, String status, String paymentStatus, String driverName, String driverPhone) {

        Map<String, Object> response = new HashMap<>();

        // Find the booking
        Optional<Booking> optional = bookingRepository.findById(bookingId);

        if (optional.isEmpty()) {
            response.put("success", false);
            response.put("message", "Booking not found with ID: " + bookingId);
            return response;
        }

        Booking booking = optional.get();

        // ── Update driver details if provided ─────────────────
        if (driverName != null) {
            booking.setDriverName(driverName.trim());
        }
        if (driverPhone != null) {
            booking.setDriverPhone(driverPhone.trim());
        }

        // ── Update booking status if provided ─────────────────
        if (status != null && !status.trim().isEmpty()) {
            booking.setStatus(status.trim());

            // If cancelled → make equipment available again
            if ("Cancelled".equalsIgnoreCase(status)) {
                equipmentService.updateAvailability(booking.getEquipmentId(), true);
            }

            // If completed → make equipment available again for next booking
            if ("Completed".equalsIgnoreCase(status)) {
                equipmentService.updateAvailability(booking.getEquipmentId(), true);
            }
        }

        // ── Update payment status if provided ─────────────────
        if (paymentStatus != null && !paymentStatus.trim().isEmpty()) {
            booking.setPaymentStatus(paymentStatus.trim());
        }

        Booking savedBooking = bookingRepository.save(booking);

        response.put("success", true);
        response.put("message", "Booking updated successfully.");
        response.put("booking", savedBooking);
        return response;
    }

    // ================================================================
    //  DELETE BOOKING
    //  Permanently removes a booking. Also restores equipment
    //  availability if the booking was active.
    // ================================================================
    public Map<String, Object> deleteBooking(String bookingId) {

        Map<String, Object> response = new HashMap<>();

        Optional<Booking> optional = bookingRepository.findById(bookingId);

        if (optional.isEmpty()) {
            response.put("success", false);
            response.put("message", "Booking not found with ID: " + bookingId);
            return response;
        }

        Booking booking = optional.get();

        // If the booking was active (not yet completed/cancelled),
        // restore the equipment's availability
        if (!"Completed".equalsIgnoreCase(booking.getStatus())
                && !"Cancelled".equalsIgnoreCase(booking.getStatus())) {
            equipmentService.updateAvailability(booking.getEquipmentId(), true);
        }

        bookingRepository.deleteById(bookingId);

        response.put("success", true);
        response.put("message", "Booking cancelled and deleted successfully.");
        return response;
    }

    // ================================================================
    //  GET BOOKING BY ID
    // ================================================================
    public Map<String, Object> getBookingById(String bookingId) {

        Map<String, Object> response = new HashMap<>();

        Optional<Booking> optional = bookingRepository.findById(bookingId);

        if (optional.isEmpty()) {
            response.put("success", false);
            response.put("message", "Booking not found.");
            return response;
        }

        response.put("success", true);
        response.put("booking", optional.get());
        return response;
    }
}
