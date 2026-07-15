package com.agrorent.model;

// ============================================================
//  User.java  –  User Model
//  MongoDB Collection: "users"
//
//  Represents all types of users in AgroRent:
//    • Farmer        – can browse and book equipment
//    • EquipmentOwner – can list and manage equipment
//    • Admin         – can manage the entire platform
// ============================================================

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "users")
public class User {

    @Id
    private String id;
    private String fullName;

    @Indexed(unique = true)
    private String phone;

    @Indexed(unique = true)
    private String email;
    private String password;
    private String role;
    private String district;
    private String village;
    private LocalDateTime createdAt;

    // ── Constructors ──────────────────────────────────────────
    public User() {
    }

    public User(String id, String fullName, String phone, String email, String password, String role, String district, String village, LocalDateTime createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.password = password;
        this.role = role;
        this.district = district;
        this.village = village;
        this.createdAt = createdAt;
    }

    // ── Getters and Setters ───────────────────────────────────
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // ── ToString ──────────────────────────────────────────────
    @Override
    public String toString() {
        return "User{" +
                "id='" + id + '\'' +
                ", fullName='" + fullName + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", password='" + password + '\'' +
                ", role='" + role + '\'' +
                ", district='" + district + '\'' +
                ", village='" + village + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
