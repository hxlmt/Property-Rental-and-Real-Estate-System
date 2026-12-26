package models;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.InputMismatchException;
 
public class Main {
 
    private static SearchApplicationModule appModule = null;
    private static LeaseManager leaseManager = null;  
    private static boolean lastLoginCancelled = false;
 
    public static void main(String[] args) {
 
        Scanner scanner = new Scanner(System.in);
 
        UserService userService = new UserService();
        PropertyManagement propertyManagement = new PropertyManagement();
        propertyManagement.setUserService(userService);
        propertyManagement.setScanner(scanner);
 
        appModule = new SearchApplicationModule(propertyManagement);
        appModule.setScanner(scanner);
        
        leaseManager = new LeaseManager();
        appModule.setLeaseManager(leaseManager);
 
        userService.loadSampleUsers();
        propertyManagement.loadSampleProperties();
 
        while (true) {
 
            System.out.println(String.format("%s", 
                "\n╔════════════════════════════════════════╗\n" +
                "║        PROPERTY RENTAL SYSTEM          ║\n" +
                "╠════════════════════════════════════════╣\n" +
                "║   [1] Register                         ║\n" +
                "║   [2] Login                            ║\n" +
                "║   [3] Exit                             ║\n" +
                "╚════════════════════════════════════════╝"));
            int choice = 0;
            while (true) {
                System.out.print("Enter selection: ");
                try {
                    choice = scanner.nextInt();
                    scanner.nextLine();
                    if (choice >=1 && choice <=3 ) {
                        break;
                    } else {
                        System.out.println("\n ERROR: Invalid selection! Please enter 1 to 3.\n");
                    }
                } catch (InputMismatchException e) {
                    System.out.println("\n ERROR: Invalid input! Please enter a number (1 to 3).\n");
                    scanner.nextLine();
                }
            }
 
            switch (choice) {
 
                case 1:
                    register(scanner, userService);
                    break;
 
                case 2:
                    User user = login(scanner, userService);
 
                    if (user != null) {
                        System.out.println(String.format("\nLogin successful!"));
                        System.out.println(String.format("Welcome back, %s!", user.getName()));
                        System.out.println(String.format("Redirecting to %s Panel...\n", user.getRole()));
 
                        appModule.setCurrentUser(user);
                        propertyManagement.setCurrentUser(user);
 
                        if (user.getRole().equals("Admin")) {
                            adminMenu(scanner, propertyManagement, userService);
                        } 
                        else if (user.getRole().equals("Agent")) {
                            agentMenu(scanner, propertyManagement);
                        } 
                        else if (user.getRole().equals("Tenant")) {
                            tenantMenu(scanner, propertyManagement);
                        }
                        else if (user.getRole().equals("Landlord")) {
                            landlordMenu(scanner, propertyManagement);
                        }
                        
                        appModule.setCurrentUser(null);
                        propertyManagement.setCurrentUser(null);
                    } else {
                        if (!lastLoginCancelled) {
                            System.out.println("\nERROR: Invalid username or password!");
                            System.out.println("Please try again.\n");
                        }
                    }
                    break;
 
                case 3:
                    System.out.println("\nThank you for using Property Rental System!");
                    System.out.println("Goodbye!\n");
                    return;
 
                default:
                    System.out.println("\nERROR: Invalid choice!");
                    System.out.println("Please select 1, 2, or 3.\n");
            }
        }
    }
 
    public static void register(Scanner scanner, UserService userService) {
 
        System.out.println(String.format(
           "\n╔════════════════════════════════════════╗\n" +
           "║           REGISTRATION                 ║\n" +
           "╠════════════════════════════════════════╣\n" +
           "║  Select Role:                          ║\n" +
           "║    [1] Tenant                          ║\n" +
           "║    [2] Agent                           ║\n" +
           "║    [3] Admin                           ║\n" +
           "║    [4] Landlord                        ║\n" +
           "║    [0] Back                            ║\n" +
           "╚════════════════════════════════════════╝"));
        System.out.print("Enter your selection: ");
        String roleLine = scanner.nextLine().trim();
        if (roleLine.equals("0") || roleLine.isEmpty()) {
            System.out.println("\nRegistration cancelled.\n");
            return;
        }
        int roleChoice;
        try {
            roleChoice = Integer.parseInt(roleLine);
        } catch (NumberFormatException e) {
            System.out.println("\nERROR: Invalid role selection.\n");
            return;
        }
        if (roleChoice < 1 || roleChoice > 4) {
            System.out.println("\nERROR: Please select 1-4 (or 0 to go back).\n");
            return;
        }
 
        System.out.println("\nENTER REGISTRATION DETAILS");
        System.out.println("----------------------------------------");
        System.out.print("Username (0 to cancel): ");
        String username = scanner.nextLine().trim();
        if (username.equals("0") || username.isEmpty()) {
            System.out.println("\nRegistration cancelled.\n");
            return;
        }
 
        System.out.print("Password (0 to cancel): ");
        String password = scanner.nextLine();
        if (password.trim().equals("0") || password.trim().isEmpty()) {
            System.out.println("\nRegistration cancelled.\n");
            return;
        }
 
        System.out.print("Name: ");
        String name = scanner.nextLine();
        while (name.trim().isEmpty()) {
        System.out.print(" Name cannot be empty. Please enter: ");
        name = scanner.nextLine();
    }
 
        System.out.print("Email: ");
        String email = scanner.nextLine();
        while (email.trim().isEmpty()) {
        System.out.print(" Email cannot be empty. Please enter: ");
        email = scanner.nextLine();
    }
 
        System.out.print("Phone: ");
        String phone = scanner.nextLine();
        while (phone.trim().isEmpty()) {
        System.out.print("Phone cannot be empty. Please enter: ");
        phone = scanner.nextLine();
    }
        System.out.println("----------------------------------------");
 
        User user;
 
        if (roleChoice == 1) {
            user = new Tenant(username, password, name, email, phone);
        } else if (roleChoice == 2) {
            user = new Agent(username, password, name, email, phone);
        } else if (roleChoice == 3){
            user = new Admin(username, password, name, email, phone);
        } else{
            user = new Landlord(username, password, name, email, phone);
        }
 
        userService.register(user);
    }
 
    public static User login(Scanner scanner, UserService userService) {
        lastLoginCancelled = false;
 
        System.out.println("\nLOGIN CREDENTIALS");
        System.out.println("----------------------------------------");
        System.out.print("Username (0 to cancel): ");
        String username = scanner.nextLine().trim();
        if (username.equals("0") || username.isEmpty()) {
            lastLoginCancelled = true;
            System.out.println("\nLogin cancelled.\n");
            return null;
        }
 
        System.out.print("Password (0 to cancel): ");
        String password = scanner.nextLine();
        if (password.trim().equals("0") || password.trim().isEmpty()) {
            lastLoginCancelled = true;
            System.out.println("\nLogin cancelled.\n");
            return null;
        }
        System.out.println("----------------------------------------");
 
        return userService.login(username, password);
    }
 
    // =========================================================
    // ADMIN MENU
    // =========================================================
    
    public static void adminMenu(Scanner scanner, PropertyManagement pm, UserService userService) {
        clearScreen();
        ReportMenu reportMenu = new ReportMenu();
        while (true) {
            System.out.println(String.format(
                "\n╔══════════════════════════════════════════════════════════════════════════════╗\n" +
                "║                           ADMIN CONTROL PANEL                                ╣\n" +
                "╠══════════════════════════════════════════════════════════════════════════════╣\n" +
                "║  PROPERTY MANAGEMENT:                                                        ║\n" +
                "║    [1] Add Property                                                          ║\n" +
                "║    [2] View All Properties                                                   ║\n" +
                "║    [3] Edit Property                                                         ║\n" +
                "║    [4] Delete Property                                                       ║\n" +
                "║                                                                              ║\n" +
                "║  APPLICATION MANAGEMENT:                                                     ║\n" +
                "║    [5] View All Applications                                                 ║\n" +
                "║    [6] Filter Applications by Status                                         ║\n" +
                "║                                                                              ║\n" +
                "║  LEASE & PAYMENT MANAGEMENT:                                                 ║\n" +
                "║    [7] View All Leases                                                       ║\n" +
                "║    [8] View All Payments                                                     ║\n" +
                "║    [9] Terminate Lease                                                       ║\n" +
                "║                                                                              ║\n" +
                "║  REPORTS:                                                                    ║\n" +
                "║    [10] Generate Reports                                                     ║\n" +
                "║                                                                              ║\n" +
                "║  [0] Logout                                                                  ║\n" +
                "╚══════════════════════════════════════════════════════════════════════════════╝"));
            int choice = 0;
            while (true) {
                System.out.print("Enter selection: ");
                try {
                    choice = scanner.nextInt();
                    scanner.nextLine();
                    if (choice >=0 && choice <=10) {
                        break;
                    } else {
                        System.out.println("\n ERROR: Invalid selection! Please enter 0 to 10.\n");
                    }
                } catch (InputMismatchException e) {
                    System.out.println("\n ERROR: Invalid input! Please enter a number (0 to 10).\n");
                    scanner.nextLine();
                }
            }
 
            switch (choice) {
                case 1: pm.addProperty(); break;
                case 2: pm.viewProperty(); break;
                case 3: pm.editProperty(); break;
                case 4: pm.deleteProperty(); break;
                case 5: appModule.adminViewAllApplications(); break;
                case 6: appModule.adminFilterByStatus(); break;
                case 7: viewAllLeases(scanner); break;
                case 8: viewAllPayments(scanner); break;
                case 9: terminateLease(scanner); break;
                case 10: reportMenu.showReportMenu(scanner, pm, leaseManager, userService); break;
                case 0: return;
                default: 
                    System.out.println("\nERROR: Invalid choice!");
                    System.out.println("Please select 0-10.\n");
                    waitEnter(scanner);
            }
        }
    }
 
    // =========================================================
    // AGENT MENU
    // =========================================================
    
    public static void agentMenu(Scanner scanner, PropertyManagement pm) {
        clearScreen();
        while (true) {
            System.out.println(String.format(
                "\n╔══════════════════════════════════════════════════════════════════════════════╗\n" +
                "║                           AGENT DASHBOARD                                    ║\n" +
                "╠══════════════════════════════════════════════════════════════════════════════╣\n" +
                "║  PROPERTY MANAGEMENT:                                                        ║\n" +
                "║    [1] Add Property                                                          ║\n" +
                "║    [2] View All Properties                                                   ║\n" +
                "║    [3] Edit Property                                                         ║\n" +
                "║    [4] Delete Property                                                       ║\n" +
                "║                                                                              ║\n" +
                "║  APPLICATION MANAGEMENT:                                                     ║\n" +
                "║    [5] View Pending Applications                                             ║\n" +
                "║    [6] Approve / Reject Application                                          ║\n" +
                "║                                                                              ║\n" +
                "║  LEASE MANAGEMENT (My Leases Only):                                          ║\n" +
                "║    [7] View My Leases                                                        ║\n" +
                "║    [8] View Payment History for My Lease                                     ║\n" +
                "║    [9] View Payment Summary for My Lease                                     ║\n" +
                "║                                                                              ║\n" +
                "║  [0] Logout                                                                  ║\n" +
                "╚══════════════════════════════════════════════════════════════════════════════╝"));
            int choice = 0;
                while (true) {
                    System.out.print("Enter selection: ");
                    try {
                        choice = scanner.nextInt();
                        scanner.nextLine();
                        if (choice >=0 && choice <= 9) {
                            break;
                        } else {
                            System.out.println("\n ERROR: Invalid selection! Please enter 0 to 9.\n");
                        }
                    } catch (InputMismatchException e) {
                        System.out.println("\n ERROR: Invalid input! Please enter a number (0 to 9).\n");
                        scanner.nextLine();
                    }
                }
 
            switch (choice) {
                case 1: pm.addProperty(); break;
                case 2: pm.viewProperty(); break;
                case 3: pm.editProperty(); break;
                case 4: pm.deleteProperty(); break;
                case 5: appModule.viewPendingApplications(); break;
                case 6: appModule.approveRejectApplication(); break;
                case 7: viewMyLeasesAsAgent(scanner); break;
                case 8: viewPaymentHistoryAsAgent(scanner); break;
                case 9: viewPaymentSummaryAsAgent(scanner); break;
                case 0: return;
                default: 
                    System.out.println("\nERROR: Invalid choice!");
                    System.out.println("Please select 0-9.\n");
                    waitEnter(scanner);
            }
        }
    }
 
    // =========================================================
    // TENANT MENU
    // =========================================================
    
    public static void tenantMenu(Scanner scanner, PropertyManagement pm) {
        clearScreen();
        while (true) {
            System.out.println(String.format(
                "\n╔══════════════════════════════════════════════════════════════════════════════════╗\n" +
                "║                               TENANT PORTAL                                      ║\n" +
                "╠══════════════════════════════════════════════════════════════════════════════════╣\n" +
                "║  SEARCH PROPERTIES:                                                              ║\n" +
                "║    [1] Search by Budget                                                          ║\n" +
                "║    [2] Search by Location                                                        ║\n" +
                "║    [3] Search by Type                                                            ║\n" +
                "║    [4] View All Available Properties                                             ║\n" +
                "║                                                                                  ║\n" +
                "║  APPLICATIONS:                                                                   ║\n" +
                "║    [5] Submit Request to View                                                    ║\n" +
                "║    [6] Submit Rental Application                                                 ║\n" +
                "║    [7] View My Applications                                                      ║\n" +
                "║    [8] Update My Application                                                     ║\n" +
                "║    [9] Cancel My Application                                                     ║\n" +
                "║                                                                                  ║\n" +
                "║  LEASE & PAYMENT:                                                                ║\n" +
                "║    [10] View My Leases                                                           ║\n" +
                "║    [11] View Payment History                                                     ║\n" +
                "║    [12] Make a Payment                                                           ║\n" +
                "║                                                                                  ║\n" +
                "║  [0] Logout                                                                      ║\n" +
                "╚══════════════════════════════════════════════════════════════════════════════════╝"));
            int choice = 0;
                while (true) {
                    System.out.print("Enter selection: ");
                    try {
                        choice = scanner.nextInt();
                        scanner.nextLine();
                        if (choice >=0  && choice <= 12) {
                            break;
                        } else {
                            System.out.println("\n ERROR: Invalid selection! Please enter 0 to 12.\n");
                        }
                    } catch (InputMismatchException e) {
                        System.out.println("\n ERROR: Invalid input! Please enter a number (0 to 12).\n");
                        scanner.nextLine();
                    }
                }
 
            switch (choice) {
                case 1: appModule.searchByBudget(); break;
                case 2: appModule.searchByLocation(); break;
                case 3: appModule.searchByType(); break;
                case 4: appModule.viewAllAvailableProperties(); break;
                case 5: appModule.submitViewingRequest(); break;
                case 6: appModule.submitRentalApplication(); break;
                case 7: appModule.viewMyApplications(); break;
                case 8: appModule.updateApplication(); break;
                case 9: appModule.cancelApplication(); break;
                case 10: viewMyLeasesAsTenant(scanner); break;
                case 11: viewPaymentHistoryAsTenant(scanner); break;
                case 12: makePaymentAsTenant(scanner); break;
                case 0: return;
                default:
                    System.out.println("\nERROR: Invalid choice!");
                    System.out.println("Please select 0-12.\n");
                    waitEnter(scanner);
            }
        }
    }
 
    // =========================================================
    // LANDLORD MENU
    // =========================================================
    
    public static void landlordMenu(Scanner scanner, PropertyManagement pm) {
        clearScreen();
        while (true) {
            System.out.println(String.format(
                "\n╔══════════════════════════════════════════════════════════════════════════════════╗\n" +
                "║                          LANDLORD DASHBOARD                                      ║\n" +
                "╠══════════════════════════════════════════════════════════════════════════════════╣\n" +
                "║  PROPERTY MANAGEMENT:                                                            ║\n" +
                "║    [1] Add New Property                                                          ║\n" +
                "║    [2] View My Properties                                                        ║\n" +
                "║    [3] Edit My Property                                                          ║\n" +
                "║    [4] Delete My Property                                                        ║\n" +
                "║                                                                                  ║\n" +
                "║  LEASE & PAYMENT VIEWING (My Properties Only):                                   ║\n" +
                "║    [5] View Leases for My Properties                                             ║\n" +
                "║    [6] View Payment History for My Property Lease                                ║\n" +
                "║    [7] View Payment Summary for My Property Lease                                ║\n" +
                "║                                                                                  ║\n" +
                "║  [0] Logout                                                                      ║\n" +
                "╚══════════════════════════════════════════════════════════════════════════════════╝"));
            int choice = 0;
                while (true) {
                    System.out.print("Enter selection: ");
                    try {
                        choice = scanner.nextInt();
                        scanner.nextLine();
                        if (choice >=0 && choice <=7) {
                            break;
                        } else {
                            System.out.println("\n ERROR: Invalid selection! Please enter 0 to 7.\n");
                        }
                    } catch (InputMismatchException e) {
                        System.out.println("\n ERROR: Invalid input! Please enter a number (0 to 7).\n");
                        scanner.nextLine();
                    }
                }
 
            switch (choice) {
                case 1: pm.addProperty(); break;
                case 2: pm.viewProperty(); break;
                case 3: pm.editProperty(); break;
                case 4: pm.deleteProperty(); break;
                case 5: viewMyLeasesAsLandlord(scanner); break;
                case 6: viewPaymentHistoryAsLandlord(scanner); break;
                case 7: viewPaymentSummaryAsLandlord(scanner); break;
                case 0: return;
                default:
                    System.out.println("\nERROR: Invalid choice!");
                    System.out.println("Please select 0-8.\n");
                    waitEnter(scanner);
            }
        }
    }
    
    // =========================================================
    // ADMIN HELPER METHODS
    // =========================================================
    
    private static void viewAllLeases(Scanner scanner) {
        if (leaseManager == null) {
            System.out.println("\nLease Manager not initialized!");
            waitEnter(scanner);
            return;
        }
        leaseManager.viewAllLeases();
        waitEnter(scanner);
    }
    
    private static void viewAllPayments(Scanner scanner) {
        if (leaseManager == null) {
            System.out.println("\nLease Manager not initialized!");
            waitEnter(scanner);
            return;
        }
        leaseManager.viewAllPayments();
        waitEnter(scanner);
    }
    
    private static void terminateLease(Scanner scanner) {
    if (leaseManager == null) {
        System.out.println("\nLease Manager not initialized!");
        waitEnter(scanner);
        return;
    }
    
    System.out.println("\n═══════════════════════════════════════════════════════════════");
    System.out.println("                     TERMINATE LEASE                            ");
    System.out.println("═══════════════════════════════════════════════════════════════");
    
    // Check if there are any leases before displaying
    if (leaseManager.getLeaseCount() == 0) {
        System.out.println("\n  No lease records found.");
        System.out.println("  Nothing to terminate.");
        waitEnter(scanner);
        return;
    }
    
    leaseManager.viewAllLeases();
    
    // Validate Lease ID input
    String leaseId = "";
    while (true) {
        System.out.print("\nEnter Lease ID to terminate (or 0 to return): ");
        leaseId = scanner.nextLine().trim();
        
        if (leaseId.equals("0")) {
            System.out.println("\nOperation cancelled. Returning to menu...");
            waitEnter(scanner);
            return;
        }
        
        if (leaseId.isEmpty()) {
            System.out.println("  Lease ID cannot be empty. Please try again.");
            continue;
        }
        
        // Check if lease exists
        Lease foundLease = leaseManager.findLeaseById(leaseId);
        if (foundLease == null) {
            System.out.println("  Lease ID '" + leaseId + "' not found. Please try again.");
            continue;
        }
        
        break;  // Valid lease ID entered
    }
    
    // Validate confirmation input
    String confirm = "";
    while (true) {
        System.out.print("Are you sure? (Y/N): ");
        confirm = scanner.nextLine().trim();
        
        if (confirm.isEmpty()) {
            System.out.println("  Please enter Y (Yes) or N (No).");
            continue;
        }
        
        if (confirm.equalsIgnoreCase("Y") || confirm.equalsIgnoreCase("N")) {
            break;
        } else {
            System.out.println("  Invalid input. Please enter Y or N.");
        }
    }
    
    if (confirm.equalsIgnoreCase("Y")) {
        leaseManager.terminateLease(leaseId);
    } else {
        System.out.println("\nOperation cancelled.");
    }
    waitEnter(scanner);
}
    
    // =========================================================
    // AGENT HELPER METHODS
    // =========================================================
    
    private static void viewMyLeasesAsAgent(Scanner scanner) {
        if (leaseManager == null || appModule.getCurrentUser() == null) {
            System.out.println("\nCannot access lease information.");
            waitEnter(scanner);
            return;
        }
        
        String agentUsername = appModule.getCurrentUsername();
        leaseManager.viewMyLeases(agentUsername);
        waitEnter(scanner);
    }
    
    private static void viewPaymentHistoryAsAgent(Scanner scanner) {
        if (leaseManager == null || appModule.getCurrentUser() == null) {
            System.out.println("\nCannot access payment information.");
            waitEnter(scanner);
            return;
        }
        
        String agentUsername = appModule.getCurrentUsername();
        ArrayList<Lease> myLeases = leaseManager.getLeasesByAgent(agentUsername);
        
        if (myLeases.isEmpty()) {
            System.out.println("\nYou have no managed leases.");
            waitEnter(scanner);
            return;
        }
        
        System.out.println("\n═══════════════════════════════════════════════════════════════");
        System.out.println("                     MY MANAGED LEASES                           ");
        System.out.println("═══════════════════════════════════════════════════════════════");
        
        for (int i = 0; i < myLeases.size(); i++) {
            Lease lease = myLeases.get(i);
            System.out.printf("  [%d] %s - %s (Tenant: %s)%n", 
                              i + 1, 
                              lease.getLeaseId(), 
                              lease.getPropertyName(),
                              lease.getTenantName());
        }
        
        int choice = 0;
        while (true) {
            System.out.print("\nSelect lease number to view payment history (0 to cancel): ");
            try {
                choice = scanner.nextInt();
                scanner.nextLine();
                if (choice >= 0 && choice <= myLeases.size()) {
                    break;
                }
                System.out.println("Invalid selection. Please enter a number between 0 and " + myLeases.size());
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine();
            }
        }
        
        if (choice > 0 && choice <= myLeases.size()) {
            Lease selected = myLeases.get(choice - 1);
            leaseManager.viewPaymentHistoryForAgent(agentUsername, selected.getLeaseId());
        }
        
        waitEnter(scanner);
    }
    
    private static void viewPaymentSummaryAsAgent(Scanner scanner) {
        if (leaseManager == null || appModule.getCurrentUser() == null) {
            System.out.println("\nCannot access payment information.");
            waitEnter(scanner);
            return;
        }
        
        String agentUsername = appModule.getCurrentUsername();
        ArrayList<Lease> myLeases = leaseManager.getLeasesByAgent(agentUsername);
        
        if (myLeases.isEmpty()) {
            System.out.println("\nYou have no managed leases.");
            waitEnter(scanner);
            return;
        }
        
        System.out.println("\n═══════════════════════════════════════════════════════════════");
        System.out.println("                     MY MANAGED LEASES                           ");
        System.out.println("═══════════════════════════════════════════════════════════════");
        
        for (int i = 0; i < myLeases.size(); i++) {
            Lease lease = myLeases.get(i);
            System.out.printf("  [%d] %s - %s (Tenant: %s)%n", 
                              i + 1, 
                              lease.getLeaseId(), 
                              lease.getPropertyName(),
                              lease.getTenantName());
        }
        
        int choice = 0;
while (true) {
    System.out.print("\nSelect lease number to view payment history (0 to cancel): ");
    try {
        choice = scanner.nextInt();
        scanner.nextLine();
        if (choice >= 0 && choice <= myLeases.size()) {
            break;
        }
        System.out.println("Invalid selection. Please enter a number between 0 and " + myLeases.size());
    } catch (InputMismatchException e) {
        System.out.println("Invalid input. Please enter a number.");
        scanner.nextLine();
    }
}
        
        if (choice > 0 && choice <= myLeases.size()) {
            Lease selected = myLeases.get(choice - 1);
            leaseManager.viewPaymentSummaryForAgent(agentUsername, selected.getLeaseId());
        }
        
        waitEnter(scanner);
    }
    
    // =========================================================
    // TENANT HELPER METHODS
    // =========================================================
    
    private static void viewMyLeasesAsTenant(Scanner scanner) {
        if (leaseManager == null || appModule.getCurrentUser() == null) {
            System.out.println("\nCannot access lease information.");
            waitEnter(scanner);
            return;
        }
 
        String tenantUsername = appModule.getCurrentUsername();
        ArrayList<Lease> myLeases = leaseManager.getAllLeasesByTenant(tenantUsername);
 
        if (myLeases.isEmpty()) {
            System.out.println("\n[!] You have no lease records.");
            waitEnter(scanner);
            return;
        }
 
        // Show summary list with numbering
        System.out.println("\n═══════════════════════════════════════════════════════════════");
        System.out.println("                        MY LEASES                               ");
        System.out.println("═══════════════════════════════════════════════════════════════");
        System.out.printf("  %-4s %-14s %-22s %-12s %-10s%n",
                          "No.", "Agreement #", "Property", "Start Date", "Status");
        System.out.println("  " + "-".repeat(66));
 
        for (int i = 0; i < myLeases.size(); i++) {
            Lease l = myLeases.get(i);
            String propName = l.getPropertyName();
            if (propName != null && propName.length() > 20) {
                propName = propName.substring(0, 17) + "...";
            }
            System.out.printf("  [%d] %-14s %-22s %-12s %-10s%n",
                              i + 1,
                              l.getLeaseId(),
                              propName,
                              l.getStartDate(),
                              l.getStatus());
        }
        System.out.println("  " + "-".repeat(66));
 
        // Prompt tenant to select a lease for full details
        int choice = 0;
        while (true) {
            System.out.print("\nEnter lease number to view full details (0 to go back): ");
            try {
                choice = scanner.nextInt();
                scanner.nextLine();
                if (choice >= 0 && choice <= myLeases.size()) {
                    break;
                }
                System.out.println("  Invalid selection. Please enter a number between 0 and " + myLeases.size() + ".");
            } catch (InputMismatchException e) {
                System.out.println("  Invalid input. Please enter a number.");
                scanner.nextLine();
            }
        }
 
        if (choice > 0) {
            Lease selected = myLeases.get(choice - 1);
            leaseManager.viewLeaseDetailsForTenant(tenantUsername, selected.getLeaseId());
        }
 
        waitEnter(scanner);
    }
    
    private static void viewPaymentHistoryAsTenant(Scanner scanner) {
        if (leaseManager == null || appModule.getCurrentUser() == null) {
            System.out.println("\nCannot access payment information.");
            waitEnter(scanner);
            return;
        }
        
        String tenantUsername = appModule.getCurrentUsername();
        ArrayList<Lease> myLeases = leaseManager.getAllLeasesByTenant(tenantUsername);
        
        if (myLeases.isEmpty()) {
            System.out.println("\nYou have no leases.");
            waitEnter(scanner);
            return;
        }
        
        System.out.println("\n═══════════════════════════════════════════════════════════════");
        System.out.println("                     MY LEASES                                   ");
        System.out.println("═══════════════════════════════════════════════════════════════");
        
        for (int i = 0; i < myLeases.size(); i++) {
            Lease lease = myLeases.get(i);
            System.out.printf("  [%d] %s - %s (Status: %s)%n", 
                              i + 1, 
                              lease.getLeaseId(), 
                              lease.getPropertyName(),
                              lease.getStatus());
        }
        
        
        int choice = 0;
while (true) {
    System.out.print("\nSelect lease number to view payment history (0 to cancel): ");
    try {
        choice = scanner.nextInt();
        scanner.nextLine();
        if (choice >= 0 && choice <= myLeases.size()) {
            break;
        }
        System.out.println("Invalid selection. Please enter a number between 0 and " + myLeases.size());
    } catch (InputMismatchException e) {
        System.out.println("Invalid input. Please enter a number.");
        scanner.nextLine();
    }
}
        
        if (choice > 0 && choice <= myLeases.size()) {
            Lease selected = myLeases.get(choice - 1);
            leaseManager.viewPaymentHistoryForTenant(tenantUsername, selected.getLeaseId());
        }
        
        waitEnter(scanner);
    }
    
    private static void makePaymentAsTenant(Scanner scanner) {
        if (leaseManager == null || appModule.getCurrentUser() == null) {
            System.out.println("\nCannot process payment.");
            waitEnter(scanner);
            return;
        }
        
        String tenantUsername = appModule.getCurrentUsername();
        ArrayList<Lease> myLeases = leaseManager.getActiveLeasesByTenant(tenantUsername);
        
        if (myLeases.isEmpty()) {
            System.out.println("\nYou have no active leases requiring payment.");
            waitEnter(scanner);
            return;
        }
        
        System.out.println("\n═══════════════════════════════════════════════════════════════");
        System.out.println("                     MAKE A PAYMENT                             ");
        System.out.println("═══════════════════════════════════════════════════════════════");
        
        for (Lease lease : myLeases) {
            leaseManager.viewPendingPayments(lease.getLeaseId());
        }
        
        System.out.print("\nEnter Payment ID to pay: ");
        String paymentId = scanner.nextLine();
        
        leaseManager.makePayment(paymentId, tenantUsername);
        
        waitEnter(scanner);
    }
    
    // =========================================================
    // LANDLORD HELPER METHODS
    // =========================================================
    
    private static void viewMyLeasesAsLandlord(Scanner scanner) {
        if (leaseManager == null || appModule.getCurrentUser() == null) {
            System.out.println("\nCannot access lease information.");
            waitEnter(scanner);
            return;
        }
        
        String landlordUsername = appModule.getCurrentUsername();
        leaseManager.viewMyLeasesAsLandlord(landlordUsername);
        waitEnter(scanner);
    }
    
    private static void viewPaymentHistoryAsLandlord(Scanner scanner) {
        if (leaseManager == null || appModule.getCurrentUser() == null) {
            System.out.println("\nCannot access payment information.");
            waitEnter(scanner);
            return;
        }
        
        String landlordUsername = appModule.getCurrentUsername();
        ArrayList<Lease> myLeases = leaseManager.getLeasesByLandlord(landlordUsername);
        
        if (myLeases.isEmpty()) {
            System.out.println("\nNo leases found for your properties.");
            waitEnter(scanner);
            return;
        }
        
        System.out.println("\n═══════════════════════════════════════════════════════════════");
        System.out.println("           LEASES FOR YOUR PROPERTIES                           ");
        System.out.println("═══════════════════════════════════════════════════════════════");
        
        for (int i = 0; i < myLeases.size(); i++) {
            Lease lease = myLeases.get(i);
            System.out.printf("  [%d] %s - %s (Tenant: %s)%n", 
                              i + 1, 
                              lease.getLeaseId(), 
                              lease.getPropertyName(),
                              lease.getTenantName());
        }
        
        int choice = 0;
while (true) {
    System.out.print("\nSelect lease number to view payment history (0 to cancel): ");
    try {
        choice = scanner.nextInt();
        scanner.nextLine();
        if (choice >= 0 && choice <= myLeases.size()) {
            break;
        }
        System.out.println("Invalid selection. Please enter a number between 0 and " + myLeases.size());
    } catch (InputMismatchException e) {
        System.out.println("Invalid input. Please enter a number.");
        scanner.nextLine();
    }
}
        
        if (choice > 0 && choice <= myLeases.size()) {
            Lease selected = myLeases.get(choice - 1);
            leaseManager.viewPaymentHistoryForLandlord(landlordUsername, selected.getLeaseId());
        }
        
        waitEnter(scanner);
    }
    
    private static void viewPaymentSummaryAsLandlord(Scanner scanner) {
        if (leaseManager == null || appModule.getCurrentUser() == null) {
            System.out.println("\nCannot access payment information.");
            waitEnter(scanner);
            return;
        }
        
        String landlordUsername = appModule.getCurrentUsername();
        ArrayList<Lease> myLeases = leaseManager.getLeasesByLandlord(landlordUsername);
        
        if (myLeases.isEmpty()) {
            System.out.println("\nNo leases found for your properties.");
            waitEnter(scanner);
            return;
        }
        
        System.out.println("\n═══════════════════════════════════════════════════════════════");
        System.out.println("           LEASES FOR YOUR PROPERTIES                           ");
        System.out.println("═══════════════════════════════════════════════════════════════");
        
        for (int i = 0; i < myLeases.size(); i++) {
            Lease lease = myLeases.get(i);
            System.out.printf("  [%d] %s - %s (Tenant: %s)%n", 
                              i + 1, 
                              lease.getLeaseId(), 
                              lease.getPropertyName(),
                              lease.getTenantName());
        }
        
        int choice = 0;
while (true) {
    System.out.print("\nSelect lease number to view payment history (0 to cancel): ");
    try {
        choice = scanner.nextInt();
        scanner.nextLine();
        if (choice >= 0 && choice <= myLeases.size()) {
            break;
        }
        System.out.println("Invalid selection. Please enter a number between 0 and " + myLeases.size());
    } catch (InputMismatchException e) {
        System.out.println("Invalid input. Please enter a number.");
        scanner.nextLine();
    }
}
        
        if (choice > 0 && choice <= myLeases.size()) {
            Lease selected = myLeases.get(choice - 1);
            leaseManager.viewPaymentSummaryForLandlord(landlordUsername, selected.getLeaseId());
        }
        
        waitEnter(scanner);
    }
    
    
    
    private static void waitEnter(Scanner scanner) {
        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();  // Always use the provided scanner
        clearScreen();
    }
 
    private static void clearScreen() {
        try {
            // For Windows
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } 
            // For Linux/Mac
            else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            // Fallback: print multiple new lines if clear fails
            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }
    
    
}