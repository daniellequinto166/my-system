package main;

import config.config;
import java.util.*;

public class main {

    // ===================== LOGIN MENU =====================
    public static void loginMenu(config db) {
        Scanner sc = new Scanner(System.in);
        char cont;

        do {
            int roleChoice = 0;
            String role = "";

            do {
                System.out.println("\n=== LOGIN AS ===");
                System.out.println("1. Super Admin");
                System.out.println("2. Admin");
                System.out.println("3. Client");
                System.out.println("4. Back to Main Menu");
                System.out.print("Enter choice: ");
                try {
                    roleChoice = Integer.parseInt(sc.nextLine());
                } catch (NumberFormatException e) {
                    roleChoice = 0;
                }

                if (roleChoice == 4) {
                    System.out.println("🔙 Returning to Main Menu...");
                    return;
                }

                switch (roleChoice) {
                    case 1: role = "Super Admin"; break;
                    case 2: role = "Admin"; break;
                    case 3: role = "Client"; break;
                    default: System.out.println("❌ Invalid choice! Try again.");
                }
            } while (roleChoice < 1 || roleChoice > 3);

            // ===================== CLIENT LOGIN =====================
            if (role.equals("Client")) {
                System.out.print("\nEnter Email: ");
                String email = sc.nextLine();
                System.out.print("Enter Password: ");
                String pass = sc.nextLine();

                String hashedPass = config.hashPassword(pass);

                List<Map<String, Object>> result = db.fetchRecords(
                        "SELECT * FROM PetOwner WHERE email = ? AND password = ?", email, hashedPass);

                if (result.isEmpty()) {
                    System.out.println("❌ Invalid client credentials!");
                } else {
                    Object statusObj = result.get(0).get("status");
                    String status = (statusObj != null) ? statusObj.toString() : "Pending";

                    if (status.equalsIgnoreCase("Pending")) {
                        System.out.println("❌ Your account is still pending admin approval!");
                    } else {
                        System.out.println("✅ Client login successful!");
                        System.out.println("Welcome, " + result.get(0).get("name"));
                        int petOwnerId = (int) result.get(0).get("pet_owner_id");
                        clientPetMenu(db, petOwnerId);
                    }
                }

            // ===================== SUPER ADMIN LOGIN =====================
            } else if (role.equals("Super Admin")) {
                System.out.print("\nEnter Username: ");
                String uname = sc.nextLine();
                System.out.print("Enter Password: ");
                String pass = sc.nextLine();

                String hashedPass = config.hashPassword(pass);

                List<Map<String, Object>> result = db.fetchRecords(
                        "SELECT * FROM tbl_user WHERE username = ? AND password = ? AND user_role = 'Super Admin'",
                        uname, hashedPass);

                if (result.isEmpty()) {
                    System.out.println("❌ Invalid Super Admin credentials!");
                } else {
                    System.out.println("✅ Super Admin login successful!");
                    superAdminMenu(db);
                }

            // ===================== ADMIN LOGIN =====================
            } else if (role.equals("Admin")) {
                System.out.print("\nEnter Username: ");
                String uname = sc.nextLine();
                System.out.print("Enter Password: ");
                String pass = sc.nextLine();

                String hashedPass = config.hashPassword(pass);

                List<Map<String, Object>> result = db.fetchRecords(
                        "SELECT * FROM tbl_user WHERE username = ? AND password = ? AND user_role = 'Admin'",
                        uname, hashedPass);

                if (result.isEmpty()) {
                    System.out.println("❌ Invalid Admin credentials!");
                } else {
                    Object statusObj = result.get(0).get("status");
                    String status = (statusObj != null) ? statusObj.toString() : "Pending";

                    if (status.equalsIgnoreCase("Pending")) {
                        System.out.println("❌ Admin account is still pending approval by Super Admin!");
                    } else {
                        System.out.println("✅ Admin login successful!");
                        adminMenu(db);
                    }
                }
            }

            System.out.print("\nDo you want to continue login? (y/n): ");
            cont = sc.nextLine().toLowerCase().charAt(0);

        } while (cont == 'y');
    }

    // ===================== REGISTER MENU =====================
    public static void registerMenu(config db) {
        Scanner sc = new Scanner(System.in);
        char cont;

        do {
            int roleChoice = 0;
            String role = "";

            do {
                System.out.println("\n=== REGISTER AS ===");
                System.out.println("1. Super Admin");
                System.out.println("2. Admin");
                System.out.println("3. Client");
                System.out.println("4. Back to Main Menu");
                System.out.print("Enter choice: ");
                try {
                    roleChoice = Integer.parseInt(sc.nextLine());
                } catch (NumberFormatException e) {
                    roleChoice = 0;
                }

                if (roleChoice == 4) {
                    System.out.println("🔙 Returning to Main Menu...");
                    return;
                }

                switch (roleChoice) {
                    case 1: role = "Super Admin"; break;
                    case 2: role = "Admin"; break;
                    case 3: role = "Client"; break;
                    default: System.out.println("❌ Invalid choice! Try again.");
                }
            } while (roleChoice < 1 || roleChoice > 3);

            System.out.println("\n=== REGISTER ACCOUNT ===");

            if (role.equals("Client")) {
                System.out.print("Full Name: ");
                String name = sc.nextLine();
                System.out.print("Email: ");
                String email = sc.nextLine();
                System.out.print("Phone Number: ");
                String phone = sc.nextLine();
                System.out.print("Password: ");
                String pass = sc.nextLine();

                String hashedPass = config.hashPassword(pass);

                String sql = "INSERT INTO PetOwner(name, email, phone_number, password, status) VALUES (?, ?, ?, ?, 'Pending')";
                db.addRecord(sql, name, email, phone, hashedPass);
                System.out.println("✅ Client registered successfully! Status: Pending (waiting for Admin approval)");

            } else {
                System.out.print("Name: ");
                String name = sc.nextLine();
                System.out.print("Username: ");
                String uname = sc.nextLine();
                System.out.print("Password: ");
                String pass = sc.nextLine();

                String hashedPass = config.hashPassword(pass);

                String status = role.equals("Admin") ? "Pending" : "Approved";
                String sql = "INSERT INTO tbl_user(name, username, password, user_role, status) VALUES (?, ?, ?, ?, ?)";
                db.addRecord(sql, name, uname, hashedPass, role, status);
                System.out.println("✅ " + role + " registered successfully! Status: " + status);
            }

            System.out.print("\nDo you want to continue registration? (y/n): ");
            cont = sc.nextLine().toLowerCase().charAt(0);

        } while (cont == 'y');
    }

    // ===================== SUPER ADMIN MENU =====================
    public static void superAdminMenu(config db) {
        Scanner sc = new Scanner(System.in);
        int choice = 0;
        do {
            System.out.println("\n=== SUPER ADMIN MENU ===");
            System.out.println("1. Approve Admins");
            System.out.println("2. Manage Pets");
            System.out.println("3. Logout");
            System.out.print("Choice: ");
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                choice = 0;
            }

            switch (choice) {
                case 1: approveAdminMenu(db); break;
                case 2: petCRUDMenu(db); break;
                case 3: System.out.println("👋 Logging out..."); break;
                default: System.out.println("❌ Invalid choice!");
            }
        } while (choice != 3);
    }

    // ===================== APPROVE ADMINS =====================
    public static void approveAdminMenu(config db) {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n=== APPROVE ADMINS ===");

        List<Map<String, Object>> pendingAdmins = db.fetchRecords(
                "SELECT user_id, name, username, user_role, status FROM tbl_user WHERE user_role = 'Admin' AND status = 'Pending'"
        );

        if (pendingAdmins.isEmpty()) {
            System.out.println("✅ No pending admin registrations found.");
            return;
        }

        System.out.printf("%-10s %-15s %-15s %-10s %-10s\n", "User ID", "Name", "Username", "Role", "Status");
        System.out.println("-----------------------------------------------------------------");
        for (Map<String, Object> admin : pendingAdmins) {
            System.out.printf("%-10s %-15s %-15s %-10s %-10s\n",
                    admin.get("user_id"),
                    admin.get("name"),
                    admin.get("username"),
                    admin.get("user_role"),
                    admin.get("status"));
        }

        System.out.print("\nEnter User ID of Admin to approve (or 0 to cancel): ");
        int userId;
        try { userId = Integer.parseInt(sc.nextLine()); } catch (NumberFormatException e) { System.out.println("❌ Invalid input!"); return; }
        if (userId == 0) return;

        db.updateRecord("UPDATE tbl_user SET status = 'Approved' WHERE user_id = ?", userId);
        System.out.println("✅ Admin approved successfully!");
    }

    // ===================== ADMIN MENU =====================
    private static void adminMenu(config db) {
        Scanner sc = new Scanner(System.in);
        int choice;
        do {
            System.out.println("\n=== ADMIN MENU ===");
            System.out.println("1. Approve Clients");
            System.out.println("2. Manage Services");
            System.out.println("3. Logout");
            System.out.print("Choice: ");
            try { choice = Integer.parseInt(sc.nextLine()); } catch (NumberFormatException e) { choice = 0; }

            switch (choice) {
                case 1: approveClientMenu(db); break;
                case 2: adminServiceMenu(db); break;
                case 3: System.out.println("👋 Logging out..."); break;
                default: System.out.println("❌ Invalid choice!");
            }
        } while (choice != 3);
    }

    // ===================== APPROVE CLIENT MENU =====================
    public static void approveClientMenu(config db) {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n=== APPROVE CLIENTS ===");

        List<Map<String, Object>> pendingClients = db.fetchRecords(
                "SELECT pet_owner_id, name, email, phone_number, status FROM PetOwner WHERE status = 'Pending'"
        );

        if (pendingClients.isEmpty()) {
            System.out.println("✅ No pending client registrations found.");
            return;
        }

        System.out.printf("%-10s %-15s %-25s %-15s %-10s\n", "Owner ID", "Name", "Email", "Phone", "Status");
        System.out.println("------------------------------------------------------------------------------------------");
        for (Map<String, Object> client : pendingClients) {
            System.out.printf("%-10s %-15s %-25s %-15s %-10s\n",
                    client.get("pet_owner_id"),
                    client.get("name"),
                    client.get("email"),
                    client.get("phone_number"),
                    client.get("status"));
        }

        System.out.print("\nEnter Pet Owner ID to approve (or 0 to cancel): ");
        int ownerId;
        try { ownerId = Integer.parseInt(sc.nextLine()); } catch (NumberFormatException e) { System.out.println("❌ Invalid input!"); return; }
        if (ownerId == 0) return;

        db.updateRecord("UPDATE PetOwner SET status = 'Approved' WHERE pet_owner_id = ?", ownerId);
        System.out.println("✅ Client approved successfully!");
    }

    // ===================== CLIENT PET MENU =====================
    public static void clientPetMenu(config db, int petOwnerId) {
        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n=== PET MENU ===");
            System.out.println("1. Add Pet");
            System.out.println("2. View Pets");
            System.out.println("3. Update Pet");
            System.out.println("4. Delete Pet");
            System.out.println("5. Manage Services");
            System.out.println("6. Back to LOGIN AS");
            System.out.print("Choice: ");

            try { choice = Integer.parseInt(sc.nextLine()); } catch (NumberFormatException e) { choice = 0; }

            switch (choice) {
                case 1: addPet(db, petOwnerId); break;
                case 2: viewPets(db, petOwnerId); break;
                case 3: updatePet(db, petOwnerId); break;
                case 4: deletePet(db, petOwnerId); break;
                case 5: clientServiceMenu(db, petOwnerId, petOwnerId); break;
                case 6: System.out.println("🔙 Returning to LOGIN AS..."); break;
                default: System.out.println("❌ Invalid choice! Please try again.");
            }

            if (choice != 6) {
                System.out.print("\nDo you want to continue in Pet Menu? (y/n): ");
                char cont = sc.nextLine().toLowerCase().charAt(0);
                if (cont != 'y') break;
            }

        } while (choice != 6);
    }

    // ===================== ADD PET =====================
    public static void addPet(config db, int petOwnerId) {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n=== ADD PET ===");
        System.out.print("Pet Name: "); String name = sc.nextLine();
        System.out.print("Species: "); String species = sc.nextLine();
        System.out.print("Breed: "); String breed = sc.nextLine();
        System.out.print("Date of Death (YYYY-MM-DD or N/A): "); String dateOfDeath = sc.nextLine();

        db.addRecord("INSERT INTO Pet(name, species, breed, date_of_death, pet_owner_id) VALUES (?, ?, ?, ?, ?)",
                name, species, breed, dateOfDeath, petOwnerId);
        System.out.println("✅ Pet added successfully!");
    }

    // ===================== VIEW PETS =====================
    public static void viewPets(config db, int petOwnerId) {
        List<Map<String, Object>> pets = db.fetchRecords("SELECT * FROM Pet WHERE pet_owner_id = ?", petOwnerId);

        if (pets.isEmpty()) { System.out.println("❌ No pets found."); return; }

        System.out.println("\n=== YOUR PETS ===");
        System.out.printf("%-10s %-15s %-15s %-15s %-15s %-15s\n", "Pet ID", "Name", "Species", "Breed", "Date of Death", "Pet_owner_id");
        System.out.println("----------------------------------------------------------------");
        for (Map<String, Object> pet : pets) {
            System.out.printf("%-10s %-15s %-15s %-15s %-15s %-15s\n",
                    pet.get("pet_id"), pet.get("name"), pet.get("species"), pet.get("breed"), pet.get("date_of_death"), pet.get("pet_owner_id"));
        }
    }

    // ===================== UPDATE PET =====================
    public static void updatePet(config db, int petOwnerId) {
        Scanner sc = new Scanner(System.in);
        viewPets(db, petOwnerId);

        System.out.print("\nEnter Pet ID to update: ");
        int petId = Integer.parseInt(sc.nextLine());

        System.out.print("New Name: "); String name = sc.nextLine();
        System.out.print("New Species: "); String species = sc.nextLine();
        System.out.print("New Breed: "); String breed = sc.nextLine();
        System.out.print("New Date of Death: "); String dod = sc.nextLine();

        db.updateRecord("UPDATE Pet SET name = ?, species = ?, breed = ?, date_of_death = ? WHERE pet_id = ? AND pet_owner_id = ?",
                name, species, breed, dod, petId, petOwnerId);

        System.out.println("✅ Pet updated successfully!");
    }

    // ===================== DELETE PET =====================
    public static void deletePet(config db, int petOwnerId) {
        Scanner sc = new Scanner(System.in);
        viewPets(db, petOwnerId);

        System.out.print("\nEnter Pet ID to delete: ");
        int petId = Integer.parseInt(sc.nextLine());

        db.deleteRecord("DELETE FROM Pet WHERE pet_id = ? AND pet_owner_id = ?", petId, petOwnerId);
        System.out.println("✅ Pet deleted successfully!");
    }

    // ===================== SUPER ADMIN PET CRUD (placeholder) =====================
    private static void petCRUDMenu(config db) {
        System.out.println("🐾 Pet management for Super Admin (future expansion).");
    }

    // ===================== CLIENT SERVICE MENU =====================
    public static void clientServiceMenu(config db, int petOwnerId, int userId) {
        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n=== SERVICE MENU ===");
            System.out.println("1. Add Service (Burial/Cremation)");
            System.out.println("2. View My Services");
            System.out.println("3. Back to PET MENU");
            System.out.print("Choice: ");

            try { choice = Integer.parseInt(sc.nextLine()); } catch (NumberFormatException e) { choice = 0; }

            switch (choice) {
                case 1: addService(db, petOwnerId, userId); break;
                case 2: viewServices(db, petOwnerId); break;
                case 3: System.out.println("🔙 Returning to PET MENU..."); break;
                default: System.out.println("❌ Invalid choice!");
            }

        } while (choice != 3);
    }
// ===================== ADD SERVICE =====================
public static void addService(config db, int petOwnerId, int userId) {
    Scanner sc = new Scanner(System.in);
    System.out.println("\n=== ADD SERVICE ===");

    List<Map<String, Object>> pets = db.fetchRecords("SELECT * FROM Pet WHERE pet_owner_id = ?", petOwnerId);
    if (pets.isEmpty()) { 
        System.out.println("❌ No pets found. Add a pet first."); 
        return; 
    }

    // Select Pet
    System.out.println("Select Pet:");
    for (Map<String, Object> pet : pets) {
        System.out.printf("%d: %s (%s)\n", pet.get("pet_id"), pet.get("name"), pet.get("species"));
    }
    System.out.print("Enter Pet ID: "); 
    int petId = Integer.parseInt(sc.nextLine());

    // Select Service Type with predefined cost
    System.out.println("Select Service Type:");
    System.out.println("1. Burial (Cost: 5000 PHP)");
    System.out.println("2. Cremation Niche (Cost: 8000 PHP)");
    System.out.print("Enter choice (1-2): ");
    int serviceChoice = Integer.parseInt(sc.nextLine());
    String serviceType = "";
    double cost = 0;

    switch (serviceChoice) {
        case 1: 
            serviceType = "Burial"; 
            cost = 5000; 
            break;
        case 2: 
            serviceType = "Cremation Niche"; 
            cost = 8000; 
            break;
        default: 
            System.out.println("❌ Invalid choice! Defaulting to Burial.");
            serviceType = "Burial";
            cost = 5000;
    }

    System.out.print("Date of Service (YYYY-MM-DD): "); 
    String dateOfService = sc.nextLine();

    // Select Space
    List<Map<String, Object>> spaces = db.fetchRecords("SELECT * FROM Burial_Cremation");
    if (spaces.isEmpty()) { 
        System.out.println("❌ No available spaces. Contact Admin."); 
        return; 
    }

    System.out.println("Select Space:");
    for (Map<String, Object> space : spaces) {
        System.out.printf("%d: %s\n", space.get("space_id"), space.get("space_name"));
    }
    System.out.print("Enter Space ID: "); 
    int spaceId = Integer.parseInt(sc.nextLine());

    // Insert service
    String sql = "INSERT INTO service(service_type, date_of_service, cost, pet_id, owner_id, user_id, space_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
    db.addRecord(sql, serviceType, dateOfService, cost, petId, petOwnerId, null, spaceId);
    System.out.println("✅ Service scheduled successfully!");
    System.out.printf("Service: %s | Cost: %.2f PHP\n", serviceType, cost);
}



    // ===================== VIEW SERVICES =====================
    public static void viewServices(config db, int petOwnerId) {
        List<Map<String, Object>> services = db.fetchRecords(
                "SELECT s.service_id, s.service_type, s.date_of_service, s.cost, p.name AS pet_name, b.space_name " +
                        "FROM service s " +
                        "JOIN Pet p ON s.pet_id = p.pet_id " +
                        "JOIN Burial_Cremation b ON s.space_id = b.space_id " +
                        "WHERE s.owner_id = ?", petOwnerId
        );

        if (services.isEmpty()) { System.out.println("❌ No services scheduled."); return; }

        System.out.println("\n=== MY SERVICES ===");
        System.out.printf("%-5s %-20s %-15s %-10s %-15s %-15s\n", "ID", "Service Type", "Date", "Cost", "Pet", "Space");
        System.out.println("--------------------------------------------------------------------------");
        for (Map<String, Object> service : services) {
            System.out.printf("%-5s %-20s %-15s %-10s %-15s %-15s\n",
                    service.get("service_id"),
                    service.get("service_type"),
                    service.get("date_of_service"),
                    service.get("cost"),
                    service.get("pet_name"),
                    service.get("space_name"));
        }
    }

    // ===================== ADMIN SERVICE MENU =====================
    public static void adminServiceMenu(config db) {
        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n=== ADMIN SERVICE MENU ===");
            System.out.println("1. View All Services");
            System.out.println("2. Assign Staff to Service");
            System.out.println("3. Back to ADMIN MENU");
            System.out.print("Choice: ");

            try { choice = Integer.parseInt(sc.nextLine()); } catch (NumberFormatException e) { choice = 0; }

            switch (choice) {
                case 1: viewAllServices(db); break;
                case 2: assignStaffToService(db); break;
                case 3: System.out.println("🔙 Returning to ADMIN MENU..."); break;
                default: System.out.println("❌ Invalid choice!");
            }

        } while (choice != 3);
    }

    // ===================== VIEW ALL SERVICES =====================
    public static void viewAllServices(config db) {
        List<Map<String, Object>> services = db.fetchRecords(
                "SELECT s.service_id, s.service_type, s.date_of_service, s.cost, p.name AS pet_name, o.name AS owner_name, u.name AS staff_name, b.space_name " +
                        "FROM service s " +
                        "JOIN Pet p ON s.pet_id = p.pet_id " +
                        "JOIN PetOwner o ON s.owner_id = o.pet_owner_id " +
                        "LEFT JOIN SystemUser u ON s.user_id = u.user_id " +
                        "JOIN Burial_Cremation b ON s.space_id = b.space_id"
        );

        if (services.isEmpty()) { System.out.println("❌ No services scheduled."); return; }

        System.out.println("\n=== ALL SERVICES ===");
        System.out.printf("%-5s %-20s %-15s %-10s %-15s %-15s %-15s %-15s\n", "ID", "Service Type", "Date", "Cost", "Pet", "Owner", "Staff", "Space");
        System.out.println("-------------------------------------------------------------------------------------------");

        for (Map<String, Object> service : services) {
            String staffName = service.get("staff_name") != null ? service.get("staff_name").toString() : "Unassigned";
            System.out.printf("%-5s %-20s %-15s %-10s %-15s %-15s %-15s %-15s\n",
                    service.get("service_id"),
                    service.get("service_type"),
                    service.get("date_of_service"),
                    service.get("cost"),
                    service.get("pet_name"),
                    service.get("owner_name"),
                    staffName,
                    service.get("space_name"));
        }
    }

    // ===================== ASSIGN STAFF =====================
    public static void assignStaffToService(config db) {
        Scanner sc = new Scanner(System.in);

        List<Map<String, Object>> services = db.fetchRecords(
                "SELECT s.service_id, s.service_type, p.name AS pet_name, o.name AS owner_name " +
                        "FROM service s " +
                        "JOIN Pet p ON s.pet_id = p.pet_id " +
                        "JOIN PetOwner o ON s.owner_id = o.pet_owner_id " +
                        "WHERE s.user_id IS NULL"
        );

        if (services.isEmpty()) { System.out.println("✅ All services already have assigned staff."); return; }

        System.out.println("Services without staff:");
        for (Map<String, Object> s : services) {
            System.out.printf("%d: %s for %s (Owner: %s)\n",
                    s.get("service_id"),
                    s.get("service_type"),
                    s.get("pet_name"),
                    s.get("owner_name"));
        }

        System.out.print("Enter Service ID to assign staff (or 0 to cancel): "); int serviceId = Integer.parseInt(sc.nextLine());
        if (serviceId == 0) return;

        List<Map<String, Object>> staff = db.fetchRecords("SELECT user_id, name FROM tbl_user");
        if (staff.isEmpty()) { System.out.println("❌ No staff available in the system."); return; }

        System.out.println("Available Staff:");
        for (Map<String, Object> s : staff) { System.out.printf("%d: %s\n", s.get("user_id"), s.get("name")); }

        System.out.print("Enter Staff ID to assign: "); int staffId = Integer.parseInt(sc.nextLine());
        db.updateRecord("UPDATE service SET user_id = ? WHERE service_ id = ?", staffId, serviceId);
        System.out.println("✅ Staff assigned successfully!");
    }

    // ===================== MAIN =====================
    public static void main(String[] args) {
        config db = new config();
        db.connectDB();
        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n===== MAIN MENU =====");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Choice: ");
            try { choice = Integer.parseInt(sc.nextLine()); } catch (NumberFormatException e) { choice = 0; }

            switch (choice) {
                case 1: loginMenu(db); break;
                case 2: registerMenu(db); break;
                case 3: System.out.println("👋 Exiting system..."); break;
                default: System.out.println("❌ Invalid choice!");
            }
        } while (choice != 3);
    }
}
