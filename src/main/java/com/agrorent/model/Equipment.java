package com.agrorent.model;

// ============================================================
//  Equipment.java  –  Equipment Model
//  MongoDB Collection: "equipment"
//
//  Represents a farm equipment item listed by an owner.
//  Examples: Tractors, Harvesters, Rotavators, Sprayers, etc.
// ============================================================

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "equipment")
public class Equipment {

    @Id
    private String id;
    private String equipmentName;
    private String category;
    private String brand;
    private String model;
    private Integer horsePower;
    private String description;
    private Double pricePerDay;
    private Double pricePerHour;

    @Indexed
    private String district;
    private String village;
    private String ownerId;
    private Boolean availability;
    private Double rating;
    private String imagePath;
    private String driverName;
    private String driverPhone;
    private Double driverFee;

    @org.springframework.data.annotation.Transient
    private String ownerName;

    private LocalDateTime createdAt;

    // ── Constructors ──────────────────────────────────────────
    public Equipment() {
    }

    public Equipment(String id, String equipmentName, String category, String brand, String model, Integer horsePower, String description, Double pricePerDay, Double pricePerHour, String district, String village, String ownerId, Boolean availability, Double rating, String imagePath, LocalDateTime createdAt) {
        this.id = id;
        this.equipmentName = equipmentName;
        this.category = category;
        this.brand = brand;
        this.model = model;
        this.horsePower = horsePower;
        this.description = description;
        this.pricePerDay = pricePerDay;
        this.pricePerHour = pricePerHour;
        this.district = district;
        this.village = village;
        this.ownerId = ownerId;
        this.availability = availability;
        this.rating = rating;
        this.imagePath = imagePath;
        this.createdAt = createdAt;
    }

    // ── Getters and Setters ───────────────────────────────────
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public void setEquipmentName(String equipmentName) {
        this.equipmentName = equipmentName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Integer getHorsePower() {
        return horsePower;
    }

    public void setHorsePower(Integer horsePower) {
        this.horsePower = horsePower;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getPricePerDay() {
        return pricePerDay;
    }

    public void setPricePerDay(Double pricePerDay) {
        this.pricePerDay = pricePerDay;
    }

    public Double getPricePerHour() {
        return pricePerHour;
    }

    public void setPricePerHour(Double pricePerHour) {
        this.pricePerHour = pricePerHour;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getVillage() {
        return village;
    }

    public void setVillage(String village) {
        this.village = village;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public Boolean getAvailability() {
        return availability;
    }

    public void setAvailability(Boolean availability) {
        this.availability = availability;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public String getDriverPhone() {
        return driverPhone;
    }

    public void setDriverPhone(String driverPhone) {
        this.driverPhone = driverPhone;
    }

    public Double getDriverFee() {
        return driverFee;
    }

    public void setDriverFee(Double driverFee) {
        this.driverFee = driverFee;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    // ── ToString ──────────────────────────────────────────────
    @Override
    public String toString() {
        return "Equipment{" +
                "id='" + id + '\'' +
                ", equipmentName='" + equipmentName + '\'' +
                ", category='" + category + '\'' +
                ", brand='" + brand + '\'' +
                ", model='" + model + '\'' +
                ", horsePower=" + horsePower +
                ", description='" + description + '\'' +
                ", pricePerDay=" + pricePerDay +
                ", pricePerHour=" + pricePerHour +
                ", district='" + district + '\'' +
                ", village='" + village + '\'' +
                ", ownerId='" + ownerId + '\'' +
                ", availability=" + availability +
                ", rating=" + rating +
                ", imagePath='" + imagePath + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
