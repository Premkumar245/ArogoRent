package com.agrorent.service;

// ============================================================
//  AdminService.java  –  Admin Business Logic
//
//  Handles all Admin-level operations:
//    1. Get all users
//    2. Delete a user (and their equipment/bookings)
//    3. Get platform statistics (dashboard summary)
//    4. Manage all equipment
//    5. Manage all bookings
//    6. Seed dummy data (for testing/demo)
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private BookingRepository bookingRepository;

    // ================================================================
    //  GET ALL USERS
    // ================================================================
    public List<User> getAllUsers() {
        List<User> users = userRepository.findAll();
        users.forEach(user -> user.setPassword(null));
        return users;
    }

    // ================================================================
    //  GET USER BY ID
    // ================================================================
    public Map<String, Object> getUserById(String userId) {
        Map<String, Object> response = new HashMap<>();
        Optional<User> optional = userRepository.findById(userId);

        if (optional.isEmpty()) {
            response.put("success", false);
            response.put("message", "User not found.");
            return response;
        }

        User user = optional.get();
        user.setPassword(null);

        response.put("success", true);
        response.put("user", user);
        return response;
    }

    // ================================================================
    //  DELETE USER
    // ================================================================
    public Map<String, Object> deleteUser(String userId) {
        Map<String, Object> response = new HashMap<>();

        if (!userRepository.existsById(userId)) {
            response.put("success", false);
            response.put("message", "User not found with ID: " + userId);
            return response;
        }

        // Delete all equipment listed by this user
        List<Equipment> userEquipment = equipmentRepository.findByOwnerId(userId);
        if (!userEquipment.isEmpty()) {
            equipmentRepository.deleteAll(userEquipment);
        }

        // Delete all bookings made by this user (as farmer)
        List<Booking> farmerBookings = bookingRepository.findByFarmerId(userId);
        if (!farmerBookings.isEmpty()) {
            bookingRepository.deleteAll(farmerBookings);
        }

        // Delete all bookings for equipment owned by this user
        List<Booking> ownerBookings = bookingRepository.findByOwnerId(userId);
        if (!ownerBookings.isEmpty()) {
            bookingRepository.deleteAll(ownerBookings);
        }

        // Finally, delete the user account
        userRepository.deleteById(userId);

        response.put("success", true);
        response.put("message", "User and all associated data deleted successfully.");
        return response;
    }

    // ================================================================
    //  GET DASHBOARD STATISTICS
    // ================================================================
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        List<User> allUsers = userRepository.findAll();
        long totalUsers    = allUsers.size();
        long totalFarmers  = allUsers.stream().filter(u -> "Farmer".equals(u.getRole())).count();
        long totalOwners   = allUsers.stream().filter(u -> "EquipmentOwner".equals(u.getRole())).count();
        long totalAdmins   = allUsers.stream().filter(u -> "Admin".equals(u.getRole())).count();

        List<Equipment> allEquipment = equipmentRepository.findAll();
        long totalEquipment    = allEquipment.size();
        long availableCount    = allEquipment.stream().filter(e -> Boolean.TRUE.equals(e.getAvailability())).count();
        long unavailableCount  = totalEquipment - availableCount;

        List<Booking> allBookings = bookingRepository.findAll();
        long totalBookings    = allBookings.size();
        long pendingBookings  = allBookings.stream().filter(b -> "Pending".equals(b.getStatus())).count();
        long confirmedBookings = allBookings.stream().filter(b -> "Confirmed".equals(b.getStatus())).count();
        long completedBookings = allBookings.stream().filter(b -> "Completed".equals(b.getStatus())).count();
        long cancelledBookings = allBookings.stream().filter(b -> "Cancelled".equals(b.getStatus())).count();

        double totalRevenue = allBookings.stream()
                .filter(b -> "Completed".equals(b.getStatus()))
                .mapToDouble(b -> b.getTotalAmount() != null ? b.getTotalAmount() : 0.0)
                .sum();

        stats.put("totalUsers",       totalUsers);
        stats.put("totalFarmers",     totalFarmers);
        stats.put("totalOwners",      totalOwners);
        stats.put("totalAdmins",      totalAdmins);
        stats.put("totalEquipment",   totalEquipment);
        stats.put("availableEquipment", availableCount);
        stats.put("unavailableEquipment", unavailableCount);
        stats.put("totalBookings",    totalBookings);
        stats.put("pendingBookings",  pendingBookings);
        stats.put("confirmedBookings", confirmedBookings);
        stats.put("completedBookings", completedBookings);
        stats.put("cancelledBookings", cancelledBookings);
        stats.put("totalRevenue",     totalRevenue);

        return stats;
    }

    // ================================================================
    //  SEED DUMMY DATA (Seeds exactly 20 Users, 30 Equipment, 20 Bookings)
    // ================================================================
    public Map<String, Object> seedDummyData() {
        Map<String, Object> response = new HashMap<>();

        // Clear existing database to ensure clean, exact counts
        userRepository.deleteAll();
        equipmentRepository.deleteAll();
        bookingRepository.deleteAll();

        // 1. Seed Admin user (1 Admin)
        User admin = new User();
        admin.setFullName("AgroRent Admin");
        admin.setEmail("admin@agrorent.com");
        admin.setPhone("9000000000");
        admin.setPassword("admin123");
        admin.setRole("Admin");
        admin.setDistrict("Chennai");
        admin.setVillage("Anna Nagar");
        admin.setCreatedAt(LocalDateTime.now());
        userRepository.save(admin);

        // 2. Seed Equipment Owners (12 Owners)
        String[][] owners = {
            {"Murugan Rajan",    "9811111111", "murugan@gmail.com",     "Coimbatore",       "Pollachi"},
            {"Selvam Kumar",     "9822222222", "selvam@gmail.com",      "Madurai",          "Usilampatti"},
            {"Arjun Pandi",      "9833333333", "arjun@gmail.com",       "Thanjavur",        "Papanasam"},
            {"Karthik Vel",      "9844444444", "karthik@gmail.com",     "Salem",            "Attur"},
            {"Balamurugan S",    "9855555555", "bala@gmail.com",        "Tiruchirappalli",  "Srirangam"},
            {"Dharani Nathan",   "9866666666", "dharani@gmail.com",     "Erode",            "Bhavani"},
            {"Senthil Prabhu",   "9877777777", "senthil@gmail.com",     "Tirunelveli",      "Palayamkottai"},
            {"Vijay Anand",      "9888888888", "vijay@gmail.com",       "Vellore",          "Katpadi"},
            {"Ramesh Gopal",     "9899999999", "ramesh@gmail.com",      "Namakkal",         "Tiruchengode"},
            {"Prakash Sunder",   "9800000001", "prakash@gmail.com",     "Dindigul",         "Natham"},
            {"Manivel Raj",      "9800000002", "manivel@gmail.com",     "Tiruppur",         "Dharapuram"},
            {"Kandasamy P",      "9800000003", "kandasamy@gmail.com",   "Kanchipuram",      "Sriperumbudur"}
        };

        List<String> ownerIds = new ArrayList<>();
        for (String[] o : owners) {
            User owner = new User();
            owner.setFullName(o[0]);
            owner.setPhone(o[1]);
            owner.setEmail(o[2]);
            owner.setPassword("owner123");
            owner.setRole("EquipmentOwner");
            owner.setDistrict(o[3]);
            owner.setVillage(o[4]);
            owner.setCreatedAt(LocalDateTime.now());
            User saved = userRepository.save(owner);
            ownerIds.add(saved.getId());
        }

        // 3. Seed Farmers (7 Farmers)
        String[][] farmers = {
            {"Rajan Manikam",    "9700000001", "rajan@gmail.com",       "Coimbatore",       "Anamalai"},
            {"Suresh Palanivel", "9700000002", "suresh@gmail.com",      "Madurai",          "Melur"},
            {"Durai Murugesan",  "9700000003", "durai@gmail.com",       "Thanjavur",        "Kumbakonam"},
            {"Mani Kannan",      "9700000004", "mani@gmail.com",        "Salem",            "Omalur"},
            {"Gopi Krishnan",    "9700000005", "gopi@gmail.com",        "Tiruppur",         "Avinashi"},
            {"Chinnasamy M",     "9700000006", "chinnasamy@gmail.com",   "Erode",            "Gobichettipalayam"},
            {"Ramasamy K",       "9700000007", "ramasamy@gmail.com",     "Tiruchirappalli",  "Lalgudi"}
        };

        List<String> farmerIds = new ArrayList<>();
        for (String[] f : farmers) {
            User farmer = new User();
            farmer.setFullName(f[0]);
            farmer.setPhone(f[1]);
            farmer.setEmail(f[2]);
            farmer.setPassword("farmer123");
            farmer.setRole("Farmer");
            farmer.setDistrict(f[3]);
            farmer.setVillage(f[4]);
            farmer.setCreatedAt(LocalDateTime.now());
            User saved = userRepository.save(farmer);
            farmerIds.add(saved.getId());
        }

        // Total Users = 1 Admin + 12 Owners + 7 Farmers = 20 Users.

        // 4. Seed Equipment (Exactly 30 items with local image paths)
        List<Equipment> equipmentList = buildEquipmentList(ownerIds);
        equipmentRepository.saveAll(equipmentList);

        // 5. Seed Bookings (Exactly 20 items)
        List<Booking> bookingList = new ArrayList<>();
        List<User> savedFarmers = userRepository.findByRole("Farmer");
        List<Equipment> savedEquipment = equipmentRepository.findAll();

        String[] statuses = {
            "Confirmed", "Pending", "Completed", "Cancelled", "Confirmed",
            "Pending", "Completed", "Completed", "Confirmed", "Pending",
            "Completed", "Cancelled", "Confirmed", "Pending", "Completed",
            "Completed", "Confirmed", "Pending", "Confirmed", "Completed"
        };
        String[] paymentStatuses = {
            "Paid", "Pending", "Paid", "Refunded", "Paid",
            "Pending", "Paid", "Paid", "Paid", "Pending",
            "Paid", "Refunded", "Paid", "Pending", "Paid",
            "Paid", "Paid", "Pending", "Paid", "Paid"
        };
        int[] dateOffsets = {-5, 2, -15, -2, -10, 5, -25, -30, -8, 8, -12, -4, -6, 3, -18, -20, -11, 4, -7, -14};
        int[] durationDays = {3, 2, 5, 2, 4, 3, 6, 4, 3, 2, 4, 3, 5, 2, 4, 3, 5, 2, 4, 3};

        for (int i = 0; i < 20; i++) {
            User farmer = savedFarmers.get(i % savedFarmers.size());
            Equipment eq = savedEquipment.get((i * 3) % savedEquipment.size());

            Booking b = new Booking();
            b.setEquipmentId(eq.getId());
            b.setEquipmentName(eq.getEquipmentName());
            b.setFarmerId(farmer.getId());
            b.setFarmerName(farmer.getFullName());
            b.setFarmerPhone(farmer.getPhone());
            b.setOwnerId(eq.getOwnerId());

            LocalDate start = LocalDate.now().plusDays(dateOffsets[i]);
            b.setBookingDate(start);
            b.setBookingTime("10:00");
            double estHours = durationDays[i] * 8.0;
            b.setEstimatedHours(estHours);
            b.setState("Tamil Nadu");
            b.setDistrict(eq.getDistrict() != null ? eq.getDistrict() : "Coimbatore");
            b.setVillage(eq.getVillage() != null ? eq.getVillage() : "Pollachi");
            b.setLandmark("Near Village Temple");
            b.setFullAddress(b.getVillage() + ", " + b.getDistrict() + ", Tamil Nadu");
            
            String[] pMethods = {"UPI", "Cash on Completion", "Google Pay", "PhonePe", "Paytm"};
            b.setPaymentMethod(pMethods[i % pMethods.length]);

            b.setStatus(statuses[i]);
            b.setPaymentStatus(paymentStatuses[i]);

            double hourlyRate = (eq.getPricePerHour() != null) ? eq.getPricePerHour() : (eq.getPricePerDay() != null ? eq.getPricePerDay() / 8.0 : 150.0);
            double total = estHours * hourlyRate;
            b.setTotalAmount(total);

            b.setCreatedAt(LocalDateTime.now().plusDays(dateOffsets[i] - 1));

            bookingList.add(b);
        }
        bookingRepository.saveAll(bookingList);

        response.put("success", true);
        response.put("message", "Dummy data seeded successfully! 20 Users, 30 Equipment, 20 Bookings. Admin: admin@agrorent.com / admin123");
        return response;
    }

    private List<Equipment> buildEquipmentList(List<String> ownerIds) {
        List<Equipment> list = new ArrayList<>();

        java.util.function.Function<Integer, String> oid =
                i -> ownerIds.isEmpty() ? "unknown" : ownerIds.get(i % ownerIds.size());

        // Coimbatore District (5 items)
        list.add(eq("Mahindra 575 DI Tractor",       "Tractor",     "Mahindra", "575 DI", 45, "Powerful 45 HP tractor suitable for all crops",               1800.0, 500.0, "Coimbatore", "Pollachi",     oid.apply(0), "assets/images/Mahindra 575 DI Tractor.webp"));
        list.add(eq("John Deere 5050D Tractor",       "Tractor",     "John Deere","5050D", 50, "50 HP 2WD tractor, ideal for large paddy fields",             2200.0, 600.0, "Coimbatore", "Mettupalayam", oid.apply(1), "assets/images/John Deere 5050D Tractor.jpg"));
        list.add(eq("Sonalika DI-60 Tractor",         "Tractor",     "Sonalika", "DI-60",  60, "Heavy-duty 60 HP tractor for hilly terrain",                  2500.0, 700.0, "Coimbatore", "Anamalai",     oid.apply(2), "assets/images/Sonalika DI-60 Tractor.jpg"));
        list.add(eq("Rotavator 7 Feet",               "Rotavator",   "Shaktiman","RT-7",   0,  "7-foot rotavator for field preparation",                      800.0,  250.0, "Coimbatore", "Pollachi",     oid.apply(3), "assets/images/Rotavator 7 Feet.jpg"));
        list.add(eq("Chaff Cutter Diesel",            "Rotavator",   "Fieldking","CC-100", 0,  "Diesel engine chaff cutter for animal fodder",                   400.0,  120.0, "Coimbatore", "Pollachi",     oid.apply(4), "assets/images/Chaff Cutter Diesel.webp"));

        // Madurai District (4 items)
        list.add(eq("Paddy Harvester Combine",        "Harvester",   "CLAAS",    "Crop Tiger 30", 63, "Self-propelled paddy harvester for wet and dry fields", 5000.0, 1800.0, "Madurai",    "Usilampatti",  oid.apply(5), "assets/images/Paddy Harvester Combine.webp"));
        list.add(eq("Power Tiller Coimbatore",        "Power Tiller","VST",      "Shakti 130",    13, "13 HP power tiller for small and marginal farmers",      600.0,  250.0, "Madurai",    "Melur",        oid.apply(6), "assets/images/Power Tiller Coimbatore.webp"));
        list.add(eq("Mini Tractor TAFE 3600",         "Tractor",     "TAFE",     "3600 DI",       36, "Compact 36 HP tractor for horticulture and small farms", 1500.0, 400.0, "Madurai",    "Dindigul Road",oid.apply(7), "assets/images/Mini Tractor TAFE 3600.jpg"));
        list.add(eq("Boom Sprayer 500 Litre",         "Sprayer",     "Aspee",    "BS-500",        0,  "500-litre boom sprayer for pesticide application",        700.0,  200.0, "Madurai",    "Thirumangalam",oid.apply(8), "assets/images/Boom Sprayer 500 Litre.jpg"));

        // Thanjavur District (4 items)
        list.add(eq("Kubota DC-70 Paddy Harvester",   "Harvester",   "Kubota",   "DC-70",  70,  "High capacity paddy harvester, cuts and threshes in one pass",4500.0, 1600.0, "Thanjavur", "Papanasam",    oid.apply(9), "assets/images/Kubota DC-70 Paddy Harvester.png"));
        list.add(eq("Tractor Mounted Sprayer",         "Sprayer",     "Indo Farm","TS-600", 0,   "Tractor-mounted 600-litre sprayer with 12m boom width",       900.0,  250.0, "Thanjavur", "Kumbakonam",   oid.apply(10), "assets/images/Tractor Mounted Sprayer.webp"));
        list.add(eq("Disc Plough 4 Disc",             "Plough",      "Shaktiman","DP-4",   0,   "4-disc plough for deep primary tillage operations",            500.0,  150.0, "Thanjavur", "Thanjavur",    oid.apply(11), "assets/images/Disc Plough 4 Disc.jpg"));
        list.add(eq("Eicher 380 Tractor",             "Tractor",     "Eicher",   "380",    38,  "38 HP utility tractor for mixed farming operations",           1600.0, 450.0, "Thanjavur", "Needamangalam",oid.apply(0), "assets/images/Eicher 380 Tractor.webp"));

        // Salem District (4 items)
        list.add(eq("New Holland 3630 TX Tractor",    "Tractor",     "New Holland","3630 TX",55, "55 HP 2WD tractor with power steering, perfect for large farms",2300.0, 650.0, "Salem",      "Attur",        oid.apply(1), "assets/images/New Holland 3630 TX Tractor.jpg"));
        list.add(eq("Maize Harvester",                "Harvester",   "John Deere","C100",   0,  "Corn/maize harvester with 2-row header",                      3500.0, 1200.0, "Salem",      "Omalur",       oid.apply(2), "assets/images/Maize Harvester.jpg"));
        list.add(eq("Seeder Multi Crop",              "Seeder",      "Fieldking", "FS-9",   0,  "9-row multi-crop seeder for paddy, wheat, and maize",         600.0,  180.0, "Salem",      "Mettur",       oid.apply(3), "assets/images/Seeder Multi Crop.webp"));
        list.add(eq("Sprayer Battery Operated",        "Sprayer",     "Aspee",    "KP-16",  0,  "Knapsack 16L battery-operated sprayer for crops",             200.0,  60.0,  "Salem",      "Attur",        oid.apply(4), "assets/images/Sprayer Battery Operated.webp"));

        // Tiruchirappalli District (4 items)
        list.add(eq("Swaraj 744 FE Tractor",          "Tractor",     "Swaraj",   "744 FE", 45, "45 HP tractor with 8+2 gear transmission",                    1900.0, 500.0, "Tiruchirappalli","Srirangam", oid.apply(5), "assets/images/Swaraj 744 FE Tractor.webp"));
        list.add(eq("Mini Power Weeder",              "Weeder",      "Kranti",   "PW-52",  5,  "5 HP power weeder for inter-row weed management",             400.0,  120.0, "Tiruchirappalli","Lalgudi",   oid.apply(6), "assets/images/Mini Power Weeder.jpg"));
        list.add(eq("Water Pump Diesel 5 HP",         "Water Pump",  "Kirloskar","Star-1", 5,  "5 HP diesel water pump for irrigation",                       350.0,  100.0, "Tiruchirappalli","Musiri",    oid.apply(7), "assets/images/Water Pump Diesel 5 HP.jpg"));
        list.add(eq("Tractor Trailer 2 Wheel",        "Tractor",     "SteelAge", "T2",     0,  "Two-wheel heavy duty steel tipping trailer",                 1000.0, 300.0, "Tiruchirappalli","Srirangam", oid.apply(8), "assets/images/Tractor Trailer 2 Wheel.webp"));

        // Erode District (4 items)
        list.add(eq("Mahindra JIVO 245 DI",           "Tractor",     "Mahindra", "JIVO 245 DI",24,"Mini tractor for vegetable and horticulture farming",      1200.0, 350.0, "Erode",      "Bhavani",      oid.apply(9), "assets/images/Mahindra JIVO 245 DI.webp"));
        list.add(eq("Paddy Transplanter 8 Row",       "Transplanter","Yanmar",   "AP8",    0,  "8-row paddy transplanter, saves 90% labor cost",              1500.0, 450.0, "Erode",      "Gobichettipalayam",oid.apply(10),"assets/images/Paddy Transplanter 8 Row.webp"));
        list.add(eq("Subsoiler 3 Tine",               "Plough",      "Fieldking", "SS-3",  0,  "3-tine subsoiler for deep subsoil loosening",                 450.0,  140.0, "Erode",      "Perundurai",   oid.apply(11), "assets/images/Subsoiler 3 Tine.jpg"));
        list.add(eq("Cultivator 9 Tyne",              "Plough",      "Shaktiman","C9",     0,  "Standard 9-tyne cultivator for soil conditioning",             600.0,  160.0, "Erode",      "Bhavani",      oid.apply(0), "assets/images/Cultivator 9 Tyne.jpg"));

        // Tirunelveli District (2 items)
        list.add(eq("Harvester Sugarcane",            "Harvester",   "Case IH",  "Austoft 7700",0,"Sugarcane harvester for large plantations",               8000.0, 2500.0, "Tirunelveli","Palayamkottai",oid.apply(1), "assets/images/Harvester Sugarcane.jpg"));
        list.add(eq("VST Shakti 165 DI Tractor",      "Tractor",     "VST",      "165 DI", 16, "Compact 16 HP 4WD tractor for orchards",                     1000.0, 300.0, "Tirunelveli","Tenkasi",      oid.apply(2), "assets/images/VST Shakti 165 DI Tractor.webp"));

        // Vellore District (2 items)
        list.add(eq("TAFE 45 DI Tractor",             "Tractor",     "TAFE",     "45 DI",  45, "45 HP single clutch tractor with oil-immersed brakes",       1800.0, 500.0, "Vellore",    "Katpadi",      oid.apply(3), "assets/images/TAFE 45 DI Tractor.jpg"));
        list.add(eq("Laser Land Leveller",            "Land Leveller","Grono",   "LL-350", 0,  "GPS-guided laser land leveller for precision farming",        2000.0, 550.0, "Vellore",    "Ambur",        oid.apply(4), "assets/images/Laser Land Leveller.jpg"));

        // Kanchipuram District (1 item)
        list.add(eq("Massey Ferguson 241 DI",         "Tractor",     "Massey F", "241 DI", 42, "42 HP tractor ideal for dry and wet soil operations",         1700.0, 480.0, "Kanchipuram", "Sriperumbudur",oid.apply(5),"assets/images/Massey Ferguson 241 DI.webp"));

        // Populate driver details sequentially for all moving vehicles
        String[] driverNames = {
            "Arumugam K", "Palani Swami", "Rengasamy P", "Muthu Kumaran",
            "Senthil Kumar", "Venkatesh S", "Kathiravan M", "Murugesan T"
        };
        String[] driverPhones = {
            "9443123456", "9443234567", "9443345678", "9443456789",
            "9443567890", "9443678901", "9443789012", "9443890123"
        };
        int idx = 0;
        int driverIdx = 0;
        for (Equipment e : list) {
            // Increase equipment hourly rate by 300 to 400 rupees
            double currentPph = e.getPricePerHour();
            double increaseAmount = 300.0 + (idx % 3) * 50.0; // 300, 350, 400
            e.setPricePerHour(currentPph + increaseAmount);
            idx++;

            String cat = e.getCategory();
            if ("Tractor".equalsIgnoreCase(cat) || "Harvester".equalsIgnoreCase(cat) || "Power Tiller".equalsIgnoreCase(cat)) {
                e.setDriverName(driverNames[driverIdx % driverNames.length]);
                e.setDriverPhone(driverPhones[driverIdx % driverPhones.length]);
                e.setDriverFee(250.0 + (driverIdx % 5) * 50.0); // Min 250, Max 450
                driverIdx++;
            }
        }

        return list;
    }

    private Equipment eq(String name, String cat, String brand, String model, int hp,
                         String desc, double ppd, double pph,
                         String district, String village, String ownerId, String imagePath) {
        Equipment e = new Equipment();
        e.setEquipmentName(name);
        e.setCategory(cat);
        e.setBrand(brand);
        e.setModel(model);
        e.setHorsePower(hp);
        e.setDescription(desc);
        e.setPricePerDay(ppd);
        e.setPricePerHour(pph);
        e.setDistrict(district);
        e.setVillage(village);
        e.setOwnerId(ownerId);
        e.setAvailability(true);
        e.setRating(3.5 + Math.random() * 1.5);
        e.setImagePath(imagePath);
        e.setCreatedAt(LocalDateTime.now());
        return e;
    }
}
