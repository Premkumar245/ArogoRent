# 🌾 AgroRent – Smart Farm Equipment Rental & Sharing Platform

> A Final Year Engineering Project built with Spring Boot 3 + MongoDB + Bootstrap 5 + Vanilla JS

---

## 📌 Project Description

**AgroRent** is a state-of-the-art decentralized farm equipment sharing and rental web application designed specifically for the agricultural landscape of Tamil Nadu, India. The platform bridges the gap between small/marginal farmers and farm equipment owners, making modern agricultural machinery (such as tractors, harvesters, power tillers, and boom sprayers) accessible, affordable, and fully manageable.

### Key Workflows Implemented:
1. **Farmer Workflow**: Register ➔ Login ➔ Browse & search machinery by name, district, or category ➔ Submit dynamic booking requests with automatic price calculation ➔ Track booking history and cancel pending bookings.
2. **Equipment Owner Workflow**: Register ➔ Login ➔ List new machinery (with images, rental rates, brand/HP specs) ➔ Edit listings ➔ Delete listings ➔ Accept/Reject incoming booking requests in real-time.
3. **Admin Workflow**: Login ➔ View platform dashboard metrics (total revenue, counts by role/availability) ➔ Audit and manage all registered users ➔ Delete users and cascade deletion to their listings/bookings ➔ Audit and delete equipment listings ➔ Cancel/delete booking records.

---

## 🏗️ Technology Stack

* **Frontend**: HTML5 (Semantic Structure), Vanilla CSS (premium dark/glassmorphic theme elements), Vanilla Javascript (Asynchronous Fetch API with async/await, DOM rendering).
* **Backend**: Spring Boot 3.3.4, Java 26 / 17, Spring MVC REST controllers.
* **Database**: MongoDB (Local Instance, Database Name: `AgroRentDB`).
* **Build Tool**: Apache Maven.

---

## 📁 Folder Structure

```
AgroRent/
├── pom.xml                     ← Maven dependencies and plugin build file
├── README.md                   ← Complete project documentation
├── frontend/                   ← Frontend assets and HTML pages
│   ├── index.html              ← Landing page (Platform introduction)
│   ├── login.html              ← Unified Role-based Login page
│   ├── register.html           ← Account creation with role selection
│   ├── dashboard.html          ← Protect dashboard for Farmers and Owners
│   ├── equipment.html          ← Browse & filter listings with search/filters
│   ├── equipment-details.html  ← Details view and booking booking-form
│   ├── booking.html            ← Booking request list (My Bookings)
│   ├── admin.html              ← Unified Admin Control Panel
│   └── assets/
│       ├── css/style.css       ← Custom styles and glassmorphism styling
│       ├── js/script.js        ← Global Fetch API helper & session manager
│       └── images/             ← Base UI placeholder images
└── src/main/java/com/agrorent/
    ├── AgroRentApplication.java ← Main entry point & directory initializer
    ├── config/
    │   ├── MongoConfig.java    ← Spring Data Mongo Configuration
    │   └── CorsConfig.java     ← Cross-Origin Resource Sharing settings
    ├── model/
    │   ├── User.java           ← User Entity (Farmer, EquipmentOwner, Admin)
    │   ├── Equipment.java      ← Equipment Entity (Details, pricing, location)
    │   └── Booking.java        ← Booking Entity (Rental dates, statuses, total)
    ├── repository/
    │   ├── UserRepository.java
    │   ├── EquipmentRepository.java
    │   └── BookingRepository.java
    ├── service/
    │   ├── AuthService.java    ← Authentication and profile edit business logic
    │   ├── EquipmentService.java ← Equipment listing logic
    │   ├── BookingService.java  ← Rental transaction calculations & logic
    │   └── AdminService.java    ← Dashboard metrics & database seeding logic
    └── controller/
        ├── AuthController.java
        ├── EquipmentController.java
        ├── BookingController.java
        └── AdminController.java
```

---

## 🔗 REST API List

### 🔑 Authentication & Profile (`/api/auth`)
* `POST /api/auth/register` : Register a new user account.
* `POST /api/auth/login` : Authenticate a user (via Email or Phone) and match role.
* `GET /api/auth/user/{id}` : Get profile details for a specific user ID.
* `PUT /api/auth/user/{id}` : Update profile details (Name, District, Village).

### 🚜 Equipment Management (`/api/equipment`)
* `GET /api/equipment` : Get all equipment items. Supports query filters (`?district=...`, `?category=...`, `?available=...`, `?search=...`).
* `GET /api/equipment/{id}` : Get detailed information for a single equipment item.
* `GET /api/equipment/owner/{ownerId}` : Get all listings owned by a specific owner ID.
* `POST /api/equipment` : Create a new equipment listing.
* `PUT /api/equipment/{id}` : Update an existing equipment listing.
* `DELETE /api/equipment/{id}` : Remove an equipment listing.

### 📅 Booking System (`/api/bookings`)
* `GET /api/bookings` : List all platform bookings (Admin view).
* `GET /api/bookings/{id}` : Fetch booking by ID.
* `GET /api/bookings/farmer/{farmerId}` : Get bookings placed by a farmer.
* `GET /api/bookings/owner/{ownerId}` : Get booking requests received by an owner.
* `POST /api/bookings` : Create a new booking request (auto-calculates total price and checks availability).
* `PUT /api/bookings/{id}` : Update booking status (Pending ➔ Confirmed ➔ Completed / Cancelled).
* `DELETE /api/bookings/{id}` : Delete or permanently clear a booking record.

### 🛡️ Administration (`/api/admin`)
* `GET /api/admin/stats` : Get counts for users, equipment, bookings, and total completed earnings.
* `POST /api/admin/seed` : Re-initialize database with standard 20 Users, 30 Equipment listings, and 20 Bookings.
* `GET /api/users` : Retrieve all registered users.
* `DELETE /api/users/{id}` : Delete a user and cascade delete their listings/bookings.

---

## 🗄️ MongoDB Collections & Sample JSON Data

The database uses three primary collections under the database `AgroRentDB`.

### 1. `users` Collection
Stores details for farmers, equipment owners, and admins.
```json
{
  "_id": { "$oid": "603d2e1b9b1e2c3d4e5f6001" },
  "fullName": "Murugan Rajan",
  "phone": "9811111111",
  "email": "murugan@gmail.com",
  "password": "owner123",
  "role": "EquipmentOwner",
  "district": "Coimbatore",
  "village": "Pollachi",
  "createdAt": { "$date": "2026-07-13T10:00:00.000Z" }
}
```

### 2. `equipment` Collection
Stores farm equipment listings with rental rates and availability.
```json
{
  "_id": { "$oid": "603d2e1b9b1e2c3d4e5f7001" },
  "equipmentName": "Mahindra 575 DI Tractor",
  "category": "Tractor",
  "brand": "Mahindra",
  "model": "575 DI",
  "horsePower": 45,
  "description": "Powerful 45 HP tractor suitable for all crops",
  "pricePerDay": 1800.0,
  "pricePerHour": 250.0,
  "district": "Coimbatore",
  "village": "Pollachi",
  "ownerId": "603d2e1b9b1e2c3d4e5f6001",
  "availability": true,
  "rating": 4.85,
  "imagePath": "https://images.unsplash.com/photo-1530267981375-f0de937f5f13?w=600",
  "createdAt": { "$date": "2026-07-13T10:01:00.000Z" }
}
```

### 3. `bookings` Collection
Stores rental booking transactions and current transaction state.
```json
{
  "_id": { "$oid": "603d2e1b9b1e2c3d4e5f8001" },
  "equipmentId": "603d2e1b9b1e2c3d4e5f7001",
  "equipmentName": "Mahindra 575 DI Tractor",
  "farmerId": "603d2e1b9b1e2c3d4e5f6101",
  "farmerName": "Rajan Manikam",
  "farmerPhone": "9700000001",
  "ownerId": "603d2e1b9b1e2c3d4e5f6001",
  "bookingDate": { "$date": "2026-07-08T00:00:00.000Z" },
  "returnDate": { "$date": "2026-07-11T00:00:00.000Z" },
  "status": "Confirmed",
  "paymentStatus": "Paid",
  "totalAmount": 5400.0,
  "createdAt": { "$date": "2026-07-07T09:00:00.000Z" }
}
```

---

## 🚀 Steps to Run & Seeding Instructions

### 1. Prerequisite Setup
* Install **JDK 17** or newer.
* Install **MongoDB Community Server** and make sure it is running locally on port `27017`.
* Install **VS Code** with the **Java Extension Pack** (includes Maven tooling).

### 2. Launch in VS Code
1. Open the `AgroRent` directory in VS Code.
2. Open a terminal and compile the Java code:
   ```powershell
   # Compiles and validates Java code
   mvn compile
   ```
3. Run the Spring Boot application:
   ```powershell
   mvn spring-boot:run
   ```
4. Wait for the terminal to print:
   ```
   ============================================================
     🌾  AgroRent Application Started Successfully!
     📍  Backend API: http://localhost:8080/api
     🌐  Frontend:    http://localhost:8080/frontend/index.html
     🍃  MongoDB:     AgroRentDB
   ============================================================
   ```

### 3. Database Seeding & Mock Data Import
The application has an automated idempotent database initializer which clears the collections and loads the full Tamil Nadu demo dataset (exactly 20 Users, 30 Equipment listings, and 20 Bookings).
1. Open your browser to: `http://localhost:8080/frontend/login.html`
2. If logging in for the first time, click **Register Free** or use the **Admin** credentials:
   * **Login ID**: `admin@agrorent.com`
   * **Password**: `admin123`
   * **Role**: Admin
3. In the **Admin Dashboard**, click the **Seed Dummy Data** button at the top right.
4. The system will display: `Database seeded successfully!`.
5. The statistics cards will instantly populate with **20 Users**, **30 Equipment listings**, and **20 Bookings**.

---

## 🛠️ Features Implemented

* **Dynamic Filters**: Search by equipment name, filter by Tamil Nadu district, select multiple categories, choose availability state, and slide by price per day in real-time.
* **Date Calculations**: Booking dates are checked to verify return date > booking date, with automatic calculation of total cost.
* **Fresh Profile Synchronization**: User profiles fetch fresh updates from the backend `/api/auth/user/{id}` to ensure data consistency in sessions.
* **Cascading Deletion**: Deleting a user as an Admin cascades down and automatically deletes their bookings, requests, and equipment listings.
* **Indian Rupee Formatting**: Consistent localization using `toLocaleString('en-IN')` for currency formatting.

---

## ⚠️ Known Limitations & Future Enhancements

### Known Limitations:
- **Plain Text Passwords**: Passwords are saved as plain text strings for simplicity in university demo presentation.
- **Client-Side Session Storage**: Authentication session is stored in browser `sessionStorage` (no JWT / cookie headers).
- **Single Image Uploads**: Only single image path URLs are stored (no image compression or multi-angle image storage).

### Future Enhancements:
- Integrate **BCrypt** hashing for password security.
- Implement **JWT (JSON Web Tokens)** on API headers.
- Hook up **SMS gateway APIs** to send mobile booking alerts to farmers.
- Implement a map-based **Geofencing / distance finder** using coordinates to display equipment closest to the farmer.
