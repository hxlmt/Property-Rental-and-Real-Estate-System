package models;
/* SOO HUI XIN
 */
import java.time.LocalDate;
import java.util.Scanner;

public class ReportMenu {
    
    private final ReportService reportService;
    private final ReportExporter exporter;
    
    public ReportMenu() {
        this.reportService = new ReportService();
        this.exporter = new ReportExporter();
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
    
    public void showReportMenu(Scanner sc, PropertyManagement propertyManagement, 
                               LeaseManager leaseManager, UserService userService) {
        while (true) {
            clearScreen(); 
            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║           REPORT MENU                ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║  1. Occupancy Report                 ║");
            System.out.println("║  2. Agent Performance Report         ║");
            System.out.println("║  3. Overdue Tenants Report           ║");
            System.out.println("║  4. Monthly Revenue Report           ║");
            System.out.println("║  5. View All Reports                 ║");
            System.out.println("║  6. Export Reports to File           ║");
            System.out.println("║  0. Back to Admin Menu               ║");
            System.out.println("╚══════════════════════════════════════╝");
            System.out.print("Enter your choice: ");
            
            String choice = sc.nextLine().trim();
            if (choice.equals("0")) {
                System.out.println("Returning to Admin Menu...");
                return;
            }
            
            try {
                Property[] properties = propertyManagement.getAllProperties();
                Lease[] leases = leaseManager.getAllLeases().toArray(new Lease[0]);
                Payment[] payments = leaseManager.getAllPayments();
                Agent[] agents = getAgentsFromUserService(userService);
                Tenant[] tenants = getTenantsFromUserService(userService);
                
                ReportBundle bundle = reportService.generateAllReports(
                    properties, leases, payments, agents, tenants, LocalDate.now()
                );
                
                switch (choice) {
                    case "1":
                        System.out.println(bundle.getOccupancyReportString(properties));
                        break;
                    case "2":
                        System.out.println(bundle.getAgentPerformanceReportString());
                        break;
                    case "3":
                        System.out.println(bundle.getOverdueReportString());
                        break;
                    case "4":
                        System.out.println(bundle.getRevenueReportString());
                        break;
                    case "5":
                        System.out.println(bundle.toConsoleString(properties));
                        break;
                    case "6":
                        exportReportToFile(sc, bundle);
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
                
                if (!choice.equals("6")) {
                    System.out.println("\nPress Enter to continue...");
                    sc.nextLine();
                }
                
            } catch (ReportException ex) {
                System.out.println("Report error: " + ex.getMessage());
                System.out.println("\nPress Enter to continue...");
                sc.nextLine();
            } catch (Exception ex) {
                System.out.println("Unexpected error: " + ex.getMessage());
                ex.printStackTrace();
                System.out.println("\nPress Enter to continue...");
                sc.nextLine();
            }
        }
    }
    
    private Agent[] getAgentsFromUserService(UserService userService) {
        User[] allUsers = userService.getAllUsers();
        java.util.ArrayList<Agent> agents = new java.util.ArrayList<>();
        for (User u : allUsers) {
            if (u != null && u instanceof Agent) {
                agents.add((Agent) u);
            }
        }
        return agents.toArray(new Agent[0]);
    }
    
    private Tenant[] getTenantsFromUserService(UserService userService) {
        User[] allUsers = userService.getAllUsers();
        java.util.ArrayList<Tenant> tenants = new java.util.ArrayList<>();
        for (User u : allUsers) {
            if (u != null && u instanceof Tenant) {
                tenants.add((Tenant) u);
            }
        }
        return tenants.toArray(new Tenant[0]);
    }
    
    private void exportReportToFile(Scanner sc, ReportBundle bundle) {
        System.out.print("Enter output file path (or 0 to cancel): ");
        String path = sc.nextLine().trim();
        
        if (path.equals("0")) {
            System.out.println("Export cancelled.");
            return;
        }
        
        if (path.isEmpty()) path = "reports_" + LocalDate.now() + ".txt";
        try {
            exporter.exportToFile(path, bundle);
            System.out.println("Exported successfully to: " + path);
        } catch (ReportException ex) {
            System.out.println("Export failed: " + ex.getMessage());
        }
        System.out.println("\nPress Enter to continue...");
        sc.nextLine();
    }
}