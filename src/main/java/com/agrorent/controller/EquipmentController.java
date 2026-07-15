package com.agrorent.controller;

// ============================================================
//  EquipmentController.java  –  Equipment REST Controller
//
//  Exposes endpoints:
//    GET    /api/equipment           – Get all equipment (with filters)
//    GET    /api/equipment/{id}      – Get equipment by ID
//    GET    /api/equipment/owner/{ownerId} – Get by owner
//    GET    /api/equipment/search    – Search by name
//    POST   /api/equipment           – Add new equipment
//    PUT    /api/equipment/{id}      – Update equipment
//    DELETE /api/equipment/{id}      – Delete equipment
// ============================================================

import com.agrorent.model.Equipment;
import com.agrorent.service.EquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/equipment")
@CrossOrigin(origins = "*")
public class EquipmentController {

    // ── Inject EquipmentService ───────────────────────────────
    @Autowired
    private EquipmentService equipmentService;

    // ================================================================
    //  GET /api/equipment
    //  Returns all equipment. Supports optional query parameters
    //  for filtering by district, category, and availability.
    //
    //  Query Parameters (all optional):
    //    ?district=Coimbatore
    //    ?category=Tractor
    //    ?available=true
    //    ?search=mahindra
    //
    //  Examples:
    //    GET /api/equipment
    //    GET /api/equipment?district=Madurai
    //    GET /api/equipment?district=Salem&category=Tractor
    //    GET /api/equipment?available=true
    // ================================================================
    @GetMapping
    public ResponseEntity<List<Equipment>> getAllEquipment(
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean available,
            @RequestParam(required = false) String search) {

        // If a search term is provided, search by name
        if (search != null && !search.trim().isEmpty()) {
            return ResponseEntity.ok(equipmentService.searchByName(search.trim()));
        }

        // Otherwise, apply district/category/availability filters
        return ResponseEntity.ok(
                equipmentService.getEquipmentWithFilters(district, category, available));
    }

    // ================================================================
    //  GET /api/equipment/{id}
    //  Returns a single equipment item by its MongoDB ID.
    //  Used on the Equipment Details page.
    // ================================================================
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getEquipmentById(@PathVariable String id) {

        Map<String, Object> result = equipmentService.getEquipmentById(id);

        if (!(Boolean) result.get("success")) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(result);
    }

    // ================================================================
    //  GET /api/equipment/owner/{ownerId}
    //  Returns all equipment listed by a specific owner.
    //  Equipment Owners use this to manage their listings.
    // ================================================================
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<Equipment>> getEquipmentByOwner(@PathVariable String ownerId) {
        return ResponseEntity.ok(equipmentService.getEquipmentByOwner(ownerId));
    }

    // ================================================================
    //  POST /api/equipment
    //  Adds a new equipment listing to the database.
    //
    //  Request Body (JSON):
    //  {
    //    "equipmentName": "Mahindra 575 DI",
    //    "category":      "Tractor",
    //    "brand":         "Mahindra",
    //    "model":         "575 DI",
    //    "horsePower":    45,
    //    "description":   "Powerful 45 HP tractor",
    //    "pricePerDay":   1800.0,
    //    "pricePerHour":  250.0,
    //    "district":      "Coimbatore",
    //    "village":       "Pollachi",
    //    "ownerId":       "<owner-mongodb-id>",
    //    "imagePath":     "/images/tractor1.jpg"
    //  }
    // ================================================================
    @PostMapping
    public ResponseEntity<Map<String, Object>> addEquipment(@RequestBody Equipment equipment) {

        Map<String, Object> result = equipmentService.addEquipment(equipment);

        if (!(Boolean) result.get("success")) {
            return ResponseEntity.badRequest().body(result);
        }

        // Return HTTP 201 Created
        return ResponseEntity.status(201).body(result);
    }

    // ================================================================
    //  PUT /api/equipment/{id}
    //  Updates an existing equipment listing.
    //  Only send the fields you want to change in the request body.
    // ================================================================
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateEquipment(
            @PathVariable String id,
            @RequestBody Equipment equipment) {

        Map<String, Object> result = equipmentService.updateEquipment(id, equipment);

        if (!(Boolean) result.get("success")) {
            return ResponseEntity.badRequest().body(result);
        }

        return ResponseEntity.ok(result);
    }

    // ================================================================
    //  DELETE /api/equipment/{id}
    //  Deletes an equipment listing permanently.
    // ================================================================
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteEquipment(@PathVariable String id) {

        Map<String, Object> result = equipmentService.deleteEquipment(id);

        if (!(Boolean) result.get("success")) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(result);
    }
}
