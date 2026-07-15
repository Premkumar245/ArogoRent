package com.agrorent.service;

// ============================================================
//  EquipmentService.java  –  Equipment Business Logic
//
//  Handles all equipment operations:
//    1. Get all equipment (with optional filters)
//    2. Get equipment by ID
//    3. Add new equipment listing
//    4. Update existing equipment
//    5. Delete equipment
//    6. Search by name
//    7. Filter by district, category, availability
// ============================================================

import com.agrorent.model.Equipment;
import com.agrorent.repository.EquipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class EquipmentService {

    // ── Inject EquipmentRepository ────────────────────────────
    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private com.agrorent.repository.UserRepository userRepository;

    // ================================================================
    //  GET ALL EQUIPMENT
    //  Returns every equipment document in the database.
    //  The frontend will apply client-side filtering on top of this.
    // ================================================================
    public List<Equipment> getAllEquipment() {
        List<Equipment> list = equipmentRepository.findAll();
        populateOwnerNames(list);
        return list;
    }

    // ================================================================
    //  GET EQUIPMENT WITH FILTERS
    //  Supports filtering by district, category, and availability.
    //  Returns appropriate list based on which filters are provided.
    // ================================================================
    public List<Equipment> getEquipmentWithFilters(String district, String category, Boolean availability) {

        boolean hasDistrict   = district != null && !district.trim().isEmpty();
        boolean hasCategory   = category != null && !category.trim().isEmpty();
        boolean hasAvailability = availability != null;

        List<Equipment> result;
        // All three filters provided
        if (hasDistrict && hasCategory && hasAvailability) {
            result = equipmentRepository.findByDistrictAndCategoryAndAvailability(
                    district, category, availability);
        }
        // District + Category only
        else if (hasDistrict && hasCategory) {
            result = equipmentRepository.findByDistrictAndCategory(district, category);
        }
        // District + Availability only
        else if (hasDistrict && hasAvailability) {
            result = equipmentRepository.findByDistrictAndAvailability(district, availability);
        }
        // District only
        else if (hasDistrict) {
            result = equipmentRepository.findByDistrict(district);
        }
        // Category only
        else if (hasCategory) {
            result = equipmentRepository.findByCategory(category);
        }
        // Availability only
        else if (hasAvailability) {
            result = equipmentRepository.findByAvailability(availability);
        }
        // No filters – return everything
        else {
            result = equipmentRepository.findAll();
        }

        populateOwnerNames(result);
        return result;
    }

    // ================================================================
    //  GET EQUIPMENT BY ID
    // ================================================================
    public Map<String, Object> getEquipmentById(String equipmentId) {

        Map<String, Object> response = new HashMap<>();

        Optional<Equipment> optional = equipmentRepository.findById(equipmentId);

        if (optional.isEmpty()) {
            response.put("success", false);
            response.put("message", "Equipment not found with ID: " + equipmentId);
            return response;
        }

        Equipment eq = optional.get();
        populateOwnerName(eq);

        response.put("success", true);
        response.put("equipment", eq);
        return response;
    }

    // ================================================================
    //  GET EQUIPMENT BY OWNER
    //  Equipment Owners use this to see their own listings.
    // ================================================================
    public List<Equipment> getEquipmentByOwner(String ownerId) {
        List<Equipment> list = equipmentRepository.findByOwnerId(ownerId);
        populateOwnerNames(list);
        return list;
    }

    // ================================================================
    //  SEARCH EQUIPMENT BY NAME
    //  Case-insensitive partial name search.
    //  Example: "trac" matches "Mahindra Tractor 575 DI"
    // ================================================================
    public List<Equipment> searchByName(String name) {
        List<Equipment> list = equipmentRepository.findByEquipmentNameContainingIgnoreCase(name);
        populateOwnerNames(list);
        return list;
    }

    // ================================================================
    //  ADD EQUIPMENT
    //  Creates a new equipment listing.
    //  Sets default values for availability, rating, createdAt.
    // ================================================================
    public Map<String, Object> addEquipment(Equipment equipment) {

        Map<String, Object> response = new HashMap<>();

        // ── Validate required fields ──────────────────────────
        if (equipment.getEquipmentName() == null || equipment.getEquipmentName().trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Equipment name is required.");
            return response;
        }

        if (equipment.getOwnerId() == null || equipment.getOwnerId().trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Owner ID is required.");
            return response;
        }

        if (equipment.getPricePerDay() == null || equipment.getPricePerDay() <= 0) {
            response.put("success", false);
            response.put("message", "Valid price per day is required.");
            return response;
        }

        // ── Validation: Check if owner has at least one running vehicle (Tractor, Harvester, or Power Tiller) before listing attachments
        String cat = equipment.getCategory();
        if (cat != null) {
            boolean isAttachment = "Rotavator".equalsIgnoreCase(cat) ||
                                  "Plough".equalsIgnoreCase(cat) ||
                                  "Seeder".equalsIgnoreCase(cat) ||
                                  "Transplanter".equalsIgnoreCase(cat) ||
                                  "Weeder".equalsIgnoreCase(cat) ||
                                  "Land Leveller".equalsIgnoreCase(cat);
            if (isAttachment) {
                List<Equipment> ownerEquip = equipmentRepository.findByOwnerId(equipment.getOwnerId());
                boolean hasVehicle = false;
                for (Equipment eq : ownerEquip) {
                    if ("Tractor".equalsIgnoreCase(eq.getCategory()) || 
                        "Harvester".equalsIgnoreCase(eq.getCategory()) || 
                        "Power Tiller".equalsIgnoreCase(eq.getCategory())) {
                        hasVehicle = true;
                        break;
                    }
                }
                if (!hasVehicle) {
                    response.put("success", false);
                    response.put("message", "You must list at least one running vehicle (Tractor, Harvester, or Power Tiller) before listing attachments like " + cat + ".");
                    return response;
                }
            }
        }

        // ── Set default values ────────────────────────────────
        // New equipment is available by default
        if (equipment.getAvailability() == null) {
            equipment.setAvailability(true);
        }

        // Default rating for new equipment
        if (equipment.getRating() == null) {
            equipment.setRating(0.0);
        }

        // Set creation timestamp
        equipment.setCreatedAt(LocalDateTime.now());

        // ── Save to MongoDB ───────────────────────────────────
        Equipment savedEquipment = equipmentRepository.save(equipment);

        response.put("success", true);
        response.put("message", "Equipment listed successfully.");
        response.put("equipment", savedEquipment);
        return response;
    }

    // ================================================================
    //  UPDATE EQUIPMENT
    //  Updates an existing equipment document.
    //  Only the provided fields will be updated.
    // ================================================================
    public Map<String, Object> updateEquipment(String equipmentId, Equipment updatedData) {

        Map<String, Object> response = new HashMap<>();

        // First, check if the equipment exists
        Optional<Equipment> optional = equipmentRepository.findById(equipmentId);

        if (optional.isEmpty()) {
            response.put("success", false);
            response.put("message", "Equipment not found with ID: " + equipmentId);
            return response;
        }

        Equipment existingEquipment = optional.get();

        // Check if updating category to an attachment
        String cat = updatedData.getCategory() != null ? updatedData.getCategory() : existingEquipment.getCategory();
        if (cat != null) {
            boolean isAttachment = "Rotavator".equalsIgnoreCase(cat) ||
                                  "Plough".equalsIgnoreCase(cat) ||
                                  "Seeder".equalsIgnoreCase(cat) ||
                                  "Transplanter".equalsIgnoreCase(cat) ||
                                  "Weeder".equalsIgnoreCase(cat) ||
                                  "Land Leveller".equalsIgnoreCase(cat);
            if (isAttachment) {
                List<Equipment> ownerEquip = equipmentRepository.findByOwnerId(existingEquipment.getOwnerId());
                boolean hasVehicle = false;
                for (Equipment eq : ownerEquip) {
                    if (eq.getId().equals(existingEquipment.getId())) {
                        continue;
                    }
                    if ("Tractor".equalsIgnoreCase(eq.getCategory()) || "Harvester".equalsIgnoreCase(eq.getCategory())) {
                        hasVehicle = true;
                        break;
                    }
                }
                if (!hasVehicle) {
                    response.put("success", false);
                    response.put("message", "You must list at least one running vehicle (Tractor or Harvester) before listing attachments like " + cat + ".");
                    return response;
                }
            }
        }

        // Update only the fields that are provided in the request
        if (updatedData.getEquipmentName() != null) {
            existingEquipment.setEquipmentName(updatedData.getEquipmentName().trim());
        }
        if (updatedData.getCategory() != null) {
            existingEquipment.setCategory(updatedData.getCategory().trim());
        }
        if (updatedData.getBrand() != null) {
            existingEquipment.setBrand(updatedData.getBrand().trim());
        }
        if (updatedData.getModel() != null) {
            existingEquipment.setModel(updatedData.getModel().trim());
        }
        if (updatedData.getHorsePower() != null) {
            existingEquipment.setHorsePower(updatedData.getHorsePower());
        }
        if (updatedData.getDescription() != null) {
            existingEquipment.setDescription(updatedData.getDescription().trim());
        }
        if (updatedData.getPricePerDay() != null) {
            existingEquipment.setPricePerDay(updatedData.getPricePerDay());
        }
        if (updatedData.getPricePerHour() != null) {
            existingEquipment.setPricePerHour(updatedData.getPricePerHour());
        }
        if (updatedData.getDistrict() != null) {
            existingEquipment.setDistrict(updatedData.getDistrict().trim());
        }
        if (updatedData.getVillage() != null) {
            existingEquipment.setVillage(updatedData.getVillage().trim());
        }
        if (updatedData.getAvailability() != null) {
            existingEquipment.setAvailability(updatedData.getAvailability());
        }
        if (updatedData.getImagePath() != null) {
            existingEquipment.setImagePath(updatedData.getImagePath());
        }
        if (updatedData.getDriverName() != null) {
            existingEquipment.setDriverName(updatedData.getDriverName().trim());
        }
        if (updatedData.getDriverPhone() != null) {
            existingEquipment.setDriverPhone(updatedData.getDriverPhone().trim());
        }
        if (updatedData.getDriverFee() != null) {
            existingEquipment.setDriverFee(updatedData.getDriverFee());
        }

        // Save the updated document
        Equipment savedEquipment = equipmentRepository.save(existingEquipment);

        response.put("success", true);
        response.put("message", "Equipment updated successfully.");
        response.put("equipment", savedEquipment);
        return response;
    }

    // ================================================================
    //  DELETE EQUIPMENT
    //  Permanently removes an equipment listing from MongoDB.
    // ================================================================
    public Map<String, Object> deleteEquipment(String equipmentId) {

        Map<String, Object> response = new HashMap<>();

        // Check if equipment exists before deleting
        if (!equipmentRepository.existsById(equipmentId)) {
            response.put("success", false);
            response.put("message", "Equipment not found with ID: " + equipmentId);
            return response;
        }

        equipmentRepository.deleteById(equipmentId);

        response.put("success", true);
        response.put("message", "Equipment deleted successfully.");
        return response;
    }

    // ================================================================
    //  UPDATE AVAILABILITY
    //  Called when a booking is Confirmed or Cancelled
    //  to toggle the equipment's availability status.
    // ================================================================
    public void updateAvailability(String equipmentId, boolean available) {
        Optional<Equipment> optional = equipmentRepository.findById(equipmentId);
        if (optional.isPresent()) {
            Equipment equipment = optional.get();
            equipment.setAvailability(available);
            equipmentRepository.save(equipment);
        }
    }

    private void populateOwnerName(Equipment eq) {
        if (eq != null && eq.getOwnerId() != null) {
            userRepository.findById(eq.getOwnerId()).ifPresent(user -> {
                eq.setOwnerName(user.getFullName());
            });
        }
    }

    private void populateOwnerNames(List<Equipment> list) {
        if (list != null) {
            list.forEach(this::populateOwnerName);
        }
    }
}
