package models;

/*
 CHIA KOH SUAN
 Main module for Property Search and Application Management

 Feature list:
  TENANT: 
    [1] searchByBudget()             Search by budget
    [2] searchByLocation()           Search by location
    [3] searchByType()               Search by type
    [4] submitViewingRequest()       Submit viewing request   [CREATE]
    [5] submitRentalApplication()    Submit rental application [CREATE]
    [6] viewMyApplications()         View my applications      [READ]
    [7] updateApplication()          Update application        [UPDATE]
    [8] cancelApplication()          Cancel application        [DELETE]
  AGENT:
    [9] agentReviewApplication()     Approve/Reject applications
  ADMIN:
    [10] adminSystemSummary()        System summary
 */

import java.util.Scanner;
import java.util.regex.Pattern; // needed for date/time validation
import java.time.LocalDate;

public class SearchApplicationModule {

    // ============================ Step 1: Declare variable ============================
    private Application[] applications;
    private int appCount;
    private PropertyManagement propManager;
    private User currentUser;
    private Scanner scn;
    private LeaseManager leaseManager;

    // ============================ Step 2: Constructor ============================
    public SearchApplicationModule(PropertyManagement propManager) {
        this.applications = new Application[100];
        this.appCount = 0;
        this.propManager = propManager;
        this.scn = new Scanner(System.in);
        this.currentUser = null;
        this.leaseManager = null;
    }

    // ============================ Step 3: Setters / Getters ============================
    public void setScanner(Scanner scanner) {
        this.scn = scanner;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public void setLeaseManager(LeaseManager leaseManager) {
        this.leaseManager = leaseManager;
    }

    public String getCurrentUsername() {
        return currentUser != null ? currentUser.getUsername() : "";
    }

    public String getCurrentUserName() {
        return currentUser != null ? currentUser.getName() : "";
    }

    public String getCurrentRole() {
        return currentUser != null ? currentUser.getRole() : "";
    }

    public int getAppCount() {
        return appCount;
    }

    public Application[] getApplications() {
        return applications;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    // ===================== Step 4: Main menu =====================
    public void showMenu() {
        switch (getCurrentRole()) {
            case "Tenant":
                showTenantMenu();
                break;
            case "Agent":
                showAgentMenu();
                break;
            case "Admin":
                showAdminMenu();
                break;
            default:
                System.out.println("[!] Unknown role: " + getCurrentRole());
        }
    }

    /*
    ===============================================================
    Tenant Menu
    ===============================================================
    */

    // ========== Step 5: Tenant menu ==========
    private void showTenantMenu() {
        while (true) {
            clearScreen();
            printBoxHeader("TENANT MENU - PROPERTY SEARCH & APPLICATION");
            System.out.printf("| %-50s|%n", " User: " + getCurrentUserName() + " (" + getCurrentUsername() + ")");
            printBoxDivider();
            System.out.println("|  1. Search by Budget                              |");
            System.out.println("|  2. Search by Location                            |");
            System.out.println("|  3. Search by Category                                |");
            System.out.println("|  4. View All Available Properties                 |");
            System.out.println("|                                                   |");
            System.out.println("|  5. Submit Request to View                        |");
            System.out.println("|  6. Submit Application to Rent                    |");
            System.out.println("|  7. View My Applications                          |");
            System.out.println("|  8. Update My Application                         |");
            System.out.println("|  9. Cancel My Application                         |");
            System.out.println("|                                                   |");
            System.out.println("|  0. Back to Role Selection                        |");
            printBoxBottom();

            int choice = readInt("Enter your choice: ", 0, 9);
            clearScreen();

            switch (choice) {
                case 1: searchByBudget();           break;
                case 2: searchByLocation();         break;
                case 3: searchByType();             break;
                case 4: viewAllAvailableProperties(); break;
                case 5: submitViewingRequest();     break;
                case 6: submitRentalApplication();  break;
                case 7: viewMyApplications();       break;
                case 8: updateApplication();        break;
                case 9: cancelApplication();        break;
                case 0:
                    System.out.println("\n  Goodbye, " + getCurrentUserName() + "!\n");
                    return;
            }
            clearScreen();
        }
    }

    // ========== Step 6: Agent menu ==========
    private void showAgentMenu() {
        while (true) {
            clearScreen();
            printBoxHeader("AGENT DASHBOARD");
            System.out.printf("| %-50s|%n", " Agent: " + getCurrentUserName() + " (" + getCurrentUsername() + ")");
            printBoxDivider();
            System.out.println("|  1. View Pending Applications                     |");
            System.out.println("|  2. Approve / Reject Application                  |");
            System.out.println("|  3. View All Properties                           |");
            System.out.println("|                                                   |");
            System.out.println("|  0. Back to Role Selection                        |");
            printBoxBottom();

            int choice = readInt("Enter your choice: ", 0, 3);
            clearScreen();

            switch (choice) {
                case 1: viewPendingApplications(); break;
                case 2: approveRejectApplication(); break;
                case 3: viewAllAvailableProperties(); break;
                case 0:
                    System.out.println("\n  Goodbye, " + getCurrentUserName() + "!\n");
                    return;
            }
            clearScreen();
        }
    }

    // ========== Step 7: Admin menu ==========
    private void showAdminMenu() {
        while (true) {
            clearScreen();
            printBoxHeader("ADMIN DASHBOARD");
            System.out.printf("| %-50s|%n", " Admin: " + getCurrentUserName() + " (" + getCurrentUsername() + ")");
            printBoxDivider();
            System.out.println("|  1. View ALL Applications                         |");
            System.out.println("|  2. Filter by Status                              |");
            System.out.println("|  3. View All Properties                           |");
            System.out.println("|  4. System Summary                                |");
            System.out.println("|                                                   |");
            System.out.println("|  0. Back to Role Selection                        |");
            printBoxBottom();

            int choice = readInt("Enter your choice: ", 0, 4);
            clearScreen();

            switch (choice) {
                case 1: adminViewAllApplications(); break;
                case 2: adminFilterByStatus();      break;
                case 3: viewAllAvailableProperties(); break;
                case 4: adminSystemSummary();       break;
                case 0:
                    System.out.println("\n  Goodbye, " + getCurrentUserName() + "!\n");
                    return;
            }
            clearScreen();
        }
    }

    /*
    =========================================================
    SEARCH FUNCTIONS
    =========================================================
    */

    // ========== Step 8: Search by budget ==========
    public void searchByBudget() {
        if (currentUser == null) { System.out.println("No user logged in!"); return; }
        clearScreen();
        printBoxHeader("SEARCH BY BUDGET");

        double maxBudget = readDouble("Enter maximum budget (RM): ");
        if (maxBudget <= 0) {
            printError("Budget must be greater than RM 0.00");
            waitEnter();
            return;
        }

        Property[] allProps = propManager.getAllProperties();
        int propCount = propManager.getPropertyCount();
        Property[] results = new Property[propCount];
        int resultCount = 0;

        for (int i = 0; i < propCount; i++) {
            Property p = allProps[i];
            if (p != null && p.getStatus().equalsIgnoreCase("Available") && p.getListingPrice() <= maxBudget) {
                results[resultCount++] = p;
            }
        }

        sortByPrice(results, resultCount);
        displayProperties(results, resultCount, "Budget Search Result");
    }

    // ========== Step 9: Search by location ==========
    public void searchByLocation() {
        if (currentUser == null) { System.out.println("No user logged in!"); return; }

        String keyword = "";
        while (keyword.isEmpty()) {
            clearScreen();
            printBoxHeader("SEARCH BY LOCATION");
            System.out.print("Enter location keyword: ");
            keyword = scn.nextLine().trim().toLowerCase();
            if (keyword.isEmpty()) {
                System.out.println("[!] Keyword cannot be empty.");
            }
        }
        clearScreen();

        Property[] allProps = propManager.getAllProperties();
        int propCount = propManager.getPropertyCount();
        Property[] results = new Property[propCount];
        int resultCount = 0;

        for (int i = 0; i < propCount; i++) {
            Property p = allProps[i];
            if (p != null && p.getStatus().equalsIgnoreCase("Available") &&
                    p.getLocation().toLowerCase().contains(keyword)) {
                results[resultCount++] = p;
            }
        }

        displayProperties(results, resultCount, "Location Search: " + keyword.toUpperCase());
    }

    // ========== Step 10: Search by type ==========
    public void searchByType() {
        if (currentUser == null) { System.out.println("No user logged in!"); return; }
        while (true) {
            clearScreen();
            printBoxHeader("SEARCH BY TYPE");
            System.out.println("|  1. Residential  (Apartment, Villa)               |");
            System.out.println("|  2. Commercial   (Office, Warehouse)              |");
            System.out.println("|  3. Specific Subtype                              |");
            System.out.println("|                                                   |");
            System.out.println("|  0. Back                                          |");
            printBoxBottom();

            int choice = readInt("Enter your choice: ", 0, 3);
            clearScreen();

            if (choice == 0) return;

            String filterType = "";
            String filterSubType = "";

            switch (choice) {
                case 1: filterType = "Residential"; break;
                case 2: filterType = "Commercial";  break;
                case 3:
                    while (true) {
                        printBoxHeader("SELECT SUBTYPE");
                        System.out.println("|  1. Apartment                                     |");
                        System.out.println("|  2. Villa                                         |");
                        System.out.println("|  3. Office                                        |");
                        System.out.println("|  4. Warehouse                                     |");
                        System.out.println("|                                                   |");
                        System.out.println("|  0. Back                                          |");
                        printBoxBottom();

                        int subChoice = readInt("Enter your sub choice: ", 0, 4);
                        clearScreen();
                        if (subChoice == 0) break;

                        switch (subChoice) {
                            case 1: filterSubType = "Apartment";  break;
                            case 2: filterSubType = "Villa";      break;
                            case 3: filterSubType = "Office";     break;
                            case 4: filterSubType = "Warehouse";  break;
                        }
                        break;
                    }
                    if (filterSubType.isEmpty()) continue;
            }

            Property[] allProps = propManager.getAllProperties();
            int propCount = propManager.getPropertyCount();
            Property[] results = new Property[propCount];
            int resultCount = 0;

            for (int i = 0; i < propCount; i++) {
                Property p = allProps[i];
                if (p == null || !p.getStatus().equalsIgnoreCase("Available")) continue;

                if (!filterType.isEmpty() && p.getCategory().equalsIgnoreCase(filterType)) {
                    results[resultCount++] = p;
                } else if (!filterSubType.isEmpty()) {
                    if (p instanceof Residential && ((Residential) p).getResType().equalsIgnoreCase(filterSubType)) {
                        results[resultCount++] = p;
                    } else if (p instanceof Commercial && ((Commercial) p).getComType().equalsIgnoreCase(filterSubType)) {
                        results[resultCount++] = p;
                    }
                }
            }

            String label = filterType.isEmpty() ? filterSubType : filterType;
            boolean searchAgain = displayPropertiesWithTypeBack(results, resultCount, "Type Search: " + label);
            if (!searchAgain) return;
        }
    }

    // ========== Step 11: View all available properties ==========
    public void viewAllAvailableProperties() {
        if (currentUser == null) { System.out.println("No user logged in!"); return; }
        clearScreen();
        printBoxHeader("ALL AVAILABLE PROPERTIES");

        Property[] allProps = propManager.getAllProperties();
        int propCount = propManager.getPropertyCount();

        System.out.println("+--------+--------------------------------+-----------+------------+----------+");
        System.out.printf( "| %-6s | %-30s | %-9s | %-10s | %-8s |%n", "ID", "Location", "Price(RM)", "Size(sqft)", "Type");
        System.out.println("+--------+--------------------------------+-----------+------------+----------+");

        int displayed = 0;
        for (int i = 0; i < propCount; i++) {
            Property p = allProps[i];
            if (p != null && p.getStatus().equalsIgnoreCase("Available")) {
                String type = "";
                if (p instanceof Residential) type = ((Residential) p).getResType();
                else if (p instanceof Commercial) type = ((Commercial) p).getComType();
                System.out.printf("| %-6s | %-30s | %-9.2f | %-10d | %-8s |%n",
                        p.getPropertyId(), p.getLocation(), p.getListingPrice(),
                        p.getSquareFootage(), type);
                displayed++;
            }
        }

        System.out.println("+--------+--------------------------------+-----------+------------+----------+");
        if (displayed == 0) System.out.println("  No available properties.");
        System.out.println("  Total shown: " + displayed);
        System.out.println();
        printBoxDivider();
        System.out.println("|  0. Back to Menu                                  |");
        printBoxBottom();
        readInt("Enter 0 to go back: ", 0, 0);
    }

    /*
    =========================================================
    APPLICATION FUNCTIONS
    =========================================================
    */

    // ========== Step 12: Submit viewing request [CREATE] ==========
    public void submitViewingRequest() {
        if (currentUser == null) { System.out.println("No user logged in!"); return; }
        clearScreen();
        printBoxHeader("SUBMIT REQUEST TO VIEW");

        if (!(currentUser instanceof Tenant)) {
            printError("Only tenants can submit viewing requests.");
            waitEnter();
            return;
        }
        Tenant currentTenant = (Tenant) currentUser;

        Property[] allProps = propManager.getAllProperties();
        int propCount = propManager.getPropertyCount();

        System.out.println("+--------+--------------------------------+-----------+-----------+");
        System.out.printf( "| %-6s | %-30s | %-9s | %-9s |%n", "ID", "Location", "Price(RM)", "Status");
        System.out.println("+--------+--------------------------------+-----------+-----------+");
        for (int i = 0; i < propCount; i++) {
            Property p = allProps[i];
            if (p != null && p.getStatus().equalsIgnoreCase("Available")) {
                System.out.printf("| %-6s | %-30s | %-9.2f | %-9s |%n",
                        p.getPropertyId(), p.getLocation(), p.getListingPrice(), p.getStatus());
            }
        }
        System.out.println("+--------+--------------------------------+-----------+-----------+");

        System.out.print("\nEnter Property ID: ");
        String propID = scn.nextLine().trim().toUpperCase();

        Property selected = findPropertyByID(propID);
        if (selected == null) {
            printError("Property not found. Please check the ID.");
            waitEnter();
            return;
        }
        if (!selected.getStatus().equalsIgnoreCase("Available")) {
            printError("Sorry, this property is no longer available.");
            waitEnter();
            return;
        }

        printBoxHeader("VIEWING REQUEST DETAILS");
        System.out.printf("| %-50s|%n", " Property : " + selected.getPropertyId() + " - " + selected.getLocation());
        System.out.printf("| %-50s|%n", " Rent     : RM " + String.format("%.2f", selected.getListingPrice()) + " /month");
        printBoxDivider();

        // *** DATE/TIME VALIDATION RESTORED ***
        String prefDate = readDate("\nPreferred Viewing Date (DD/MM/YYYY): ");
        String prefTime = readTime("\nPreferred Viewing Time (e.g. 10:00 AM): ");

        System.out.print("\nAdditional Notes (Enter to skip): ");
        String notes = scn.nextLine().trim();
        printBoxBottom();

        if (appCount >= applications.length) {
            printError("System full. Please try again later.");
            waitEnter();
            return;
        }

        String appID = "VR" + String.format("%03d", appCount + 1);
        String today = LocalDate.now().toString();

        applications[appCount++] = new ViewingRequest(appID, currentTenant, selected, today, prefDate, prefTime, notes);

        printBoxHeader("REQUEST SUBMITTED SUCCESSFULLY");
        System.out.printf("| %-50s|%n", " Application ID : " + appID);
        System.out.printf("| %-50s|%n", " Property ID    : " + propID);
        System.out.printf("| %-50s|%n", " Viewing On     : " + prefDate + " at " + prefTime);
        System.out.printf("| %-50s|%n", " Status         : Pending");
        printBoxBottom();
        waitEnter();
    }

    // ========== Step 13: Submit rental application [CREATE] ==========
    public void submitRentalApplication() {
        if (currentUser == null) { System.out.println("No user logged in!"); return; }
        clearScreen();
        printBoxHeader("SUBMIT APPLICATION TO RENT");

        if (!(currentUser instanceof Tenant)) {
            printError("Only tenants can submit rental applications.");
            waitEnter();
            return;
        }
        Tenant currentTenant = (Tenant) currentUser;

        Property[] allProps = propManager.getAllProperties();
        int propCount = propManager.getPropertyCount();

        System.out.println("+--------+--------------------------------+-----------+-----------+");
        System.out.printf( "| %-6s | %-30s | %-9s | %-9s |%n", "ID", "Location", "Price(RM)", "Status");
        System.out.println("+--------+--------------------------------+-----------+-----------+");
        for (int i = 0; i < propCount; i++) {
            Property p = allProps[i];
            if (p != null && p.getStatus().equalsIgnoreCase("Available")) {
                System.out.printf("| %-6s | %-30s | %-9.2f | %-9s |%n",
                        p.getPropertyId(), p.getLocation(), p.getListingPrice(), p.getStatus());
            }
        }
        System.out.println("+--------+--------------------------------+-----------+-----------+");

        System.out.print("\nEnter Property ID: ");
        String propID = scn.nextLine().trim().toUpperCase();

        Property selected = findPropertyByID(propID);
        if (selected == null) {
            printError("Property not found. Please check the ID.");
            waitEnter();
            return;
        }
        if (!selected.getStatus().equalsIgnoreCase("Available")) {
            printError("Sorry, this property is no longer available.");
            waitEnter();
            return;
        }

        printBoxHeader("RENTAL APPLICATION DETAILS");
        System.out.printf("| %-50s|%n", " Property : " + selected.getPropertyId() + " - " + selected.getLocation());
        System.out.printf("| %-50s|%n", " Rent     : RM " + String.format("%.2f", selected.getListingPrice()) + " /month");
        printBoxDivider();

        // *** DATE VALIDATION RESTORED ***
        String moveInDate = readDate("\nDesired Move-in Date (DD/MM/YYYY): ");

        int leaseDuration = readInt("\nLease Duration (1-36 months): ", 1, 36);

        System.out.print("\nIntroduce yourself (optional): ");
        String message = scn.nextLine();
        printBoxBottom();

        if (appCount >= applications.length) {
            printError("System full. Please try again later.");
            waitEnter();
            return;
        }

        String appID = "RA" + String.format("%03d", appCount + 1);
        String today = LocalDate.now().toString();

        applications[appCount++] = new RentalApplication(appID, currentTenant, selected, today, moveInDate, leaseDuration, message);

        double estimatedTotal = selected.getListingPrice() * leaseDuration;

        printBoxHeader("APPLICATION SUBMITTED SUCCESSFULLY");
        System.out.printf("| %-50s|%n", " Application ID  : " + appID);
        System.out.printf("| %-50s|%n", " Property ID     : " + propID);
        System.out.printf("| %-50s|%n", " Monthly Rent    : RM " + String.format("%.2f", selected.getListingPrice()));
        System.out.printf("| %-50s|%n", " Duration        : " + leaseDuration + " month(s)");
        System.out.printf("| %-50s|%n", " Estimated Total : RM " + String.format("%.2f", estimatedTotal));
        System.out.printf("| %-50s|%n", " Status          : Pending");
        printBoxBottom();
        waitEnter();
    }

    // ========== Step 14: View my applications [READ] ==========
    public void viewMyApplications() {
        if (currentUser == null) { System.out.println("No user logged in!"); return; }
        while (true) {
            clearScreen();
            printBoxHeader("MY APPLICATIONS");

            System.out.println("+----------+----------------------+----------+----------+");
            System.out.printf( "| %-8s | %-20s | %-8s | %-8s |%n", "App ID", "Type", "Property", "Status");
            System.out.println("+----------+----------------------+----------+----------+");

            boolean found = false;
            for (int i = 0; i < appCount; i++) {
                Application app = applications[i];
                Tenant appTenant = app.getTenant();
                if (appTenant != null && appTenant.getUsername().equals(getCurrentUsername())) {
                    System.out.printf("| %-8s | %-20s | %-8s | %-8s |%n",
                            app.getApplicationID(),
                            app.getApplicationType(),
                            app.getProperty() != null ? app.getProperty().getPropertyId() : "N/A",
                            app.getStatus());
                    found = true;
                }
            }
            System.out.println("+----------+----------------------+----------+----------+");

            if (!found) {
                System.out.println("  You have no applications yet.");
                System.out.println();
                printBoxDivider();
                System.out.println("|  0. Back to Menu                                  |");
                printBoxBottom();
                waitEnter();
                return;
            }

            System.out.println();
            printBoxDivider();
            System.out.println("|  Enter App ID to view full details.               |");
            System.out.println("|  0. Back to Menu                                  |");
            printBoxBottom();

            String choice = readAppID("Enter App ID to view details, or 0 to go back: ");
            if (choice.equals("0")) return;

            boolean detailFound = false;
            for (int i = 0; i < appCount; i++) {
                Application app = applications[i];
                Tenant appTenant = app.getTenant();
                if (appTenant != null && appTenant.getUsername().equals(getCurrentUsername())
                        && app.getApplicationID().equalsIgnoreCase(choice)) {
                    clearScreen();
                    printBoxHeader("APPLICATION DETAILS - " + choice);
                    app.displaySummary();
                    System.out.println();
                    printBoxDivider();
                    System.out.println("|  0. Back                                          |");
                    printBoxBottom();
                    waitEnter();
                    detailFound = true;
                    break;
                }
            }
            if (!detailFound) {
                printError("Application ID \"" + choice + "\" not found. Please try again.");
                waitEnter();
            }
        }
    }

    // ========== Step 15: Update application [UPDATE] ==========
    public void updateApplication() {
        if (currentUser == null) { System.out.println("No user logged in!"); return; }
        clearScreen();
        printBoxHeader("UPDATE APPLICATION");

        System.out.println("+----------+----------------------+----------+----------+");
        System.out.printf( "| %-8s | %-20s | %-8s | %-8s |%n", "App ID", "Type", "Property", "Status");
        System.out.println("+----------+----------------------+----------+----------+");

        boolean hasPending = false;
        for (int i = 0; i < appCount; i++) {
            Application app = applications[i];
            Tenant appTenant = app.getTenant();
            if (appTenant != null && appTenant.getUsername().equals(getCurrentUsername())
                    && app.getStatus().equalsIgnoreCase("Pending")) {
                System.out.printf("| %-8s | %-20s | %-8s | %-8s |%n",
                        app.getApplicationID(),
                        app.getApplicationType(),
                        app.getProperty() != null ? app.getProperty().getPropertyId() : "N/A",
                        app.getStatus());
                hasPending = true;
            }
        }
        System.out.println("+----------+----------------------+----------+----------+");

        if (!hasPending) {
            System.out.println("No pending applications to update.");
            waitEnter();
            return;
        }
        System.out.println();

        String targetID = readAppID("Enter Application ID to update (or 0 to cancel): ");
        if (targetID.equals("0")) return;

        int foundIdx = -1;
        for (int i = 0; i < appCount; i++) {
            Application app = applications[i];
            Tenant appTenant = app.getTenant();
            if (app.getApplicationID().equalsIgnoreCase(targetID)
                    && appTenant != null && appTenant.getUsername().equals(getCurrentUsername())) {
                foundIdx = i;
                break;
            }
        }

        if (foundIdx == -1) {
            printError("Application not found.");
            waitEnter();
            return;
        }

        Application target = applications[foundIdx];

        if (!target.getStatus().equalsIgnoreCase("Pending")) {
            printError("Only Pending applications can be updated.");
            waitEnter();
            return;
        }

        clearScreen();
        printBoxHeader("UPDATING: " + targetID);

        if (target instanceof ViewingRequest) {
            ViewingRequest vr = (ViewingRequest) target;

            System.out.printf("\n  Current Date  : %s%n", vr.getPreferredDate());
            System.out.print("  New Date DD/MM/YYYY (Enter to keep): ");
            String newDate = scn.nextLine().trim();
            // *** DATE VALIDATION RESTORED ***
            if (!newDate.isEmpty()) {
                while (!isValidDate(newDate)) {
                    printError("Invalid date format. Please use DD/MM/YYYY (e.g. 25/12/2026).");
                    System.out.print("  New Date DD/MM/YYYY: ");
                    newDate = scn.nextLine().trim();
                }
                vr.setPreferredDate(newDate);
            }

            System.out.printf("\n  Current Time  : %s%n", vr.getPreferredTime());
            System.out.print("  New Time e.g. 10:00 AM (Enter to keep): ");
            String newTime = scn.nextLine().trim();
            // *** TIME VALIDATION RESTORED ***
            if (!newTime.isEmpty()) {
                while (!isValidTime(newTime)) {
                    printError("Invalid time format. Please use HH:MM AM or HH:MM PM.");
                    System.out.print("  New Time: ");
                    newTime = scn.nextLine().trim();
                }
                vr.setPreferredTime(newTime);
            }

            System.out.printf("\n  Current Notes : %s%n", vr.getAddNote());
            System.out.print("  New Notes (Enter to keep): ");
            String newNotes = scn.nextLine().trim();
            if (!newNotes.isEmpty()) vr.setAddNote(newNotes);

        } else if (target instanceof RentalApplication) {
            RentalApplication ra = (RentalApplication) target;

            System.out.printf("\n  Current Move-in : %s%n", ra.getMoveInDate());
            System.out.print("  New Move-in Date DD/MM/YYYY (Enter to keep): ");
            String newDate = scn.nextLine().trim();
            // *** DATE VALIDATION RESTORED ***
            if (!newDate.isEmpty()) {
                while (!isValidDate(newDate)) {
                    printError("Invalid date format. Please use DD/MM/YYYY.");
                    System.out.print("  New Move-in Date DD/MM/YYYY: ");
                    newDate = scn.nextLine().trim();
                }
                ra.setMoveInDate(newDate);
            }

            System.out.printf("\n  Current Message : %s%n", ra.getTenantMessage());
            System.out.print("  New Message (Enter to keep): ");
            String newMsg = scn.nextLine().trim();
            if (!newMsg.isEmpty()) ra.setTenantMessage(newMsg);
        }

        clearScreen();
        printBoxHeader("UPDATED SUCCESSFULLY");
        target.displaySummary();
        System.out.println();
        printBoxBottom();
        waitEnter();
    }

    // ========== Step 16: Cancel application [DELETE] ==========
    public void cancelApplication() {
        if (currentUser == null) { System.out.println("No user logged in!"); return; }
        clearScreen();
        printBoxHeader("CANCEL APPLICATION");

        System.out.println("+----------+----------------------+----------+----------+");
        System.out.printf( "| %-8s | %-20s | %-8s | %-8s |%n", "App ID", "Type", "Property", "Status");
        System.out.println("+----------+----------------------+----------+----------+");

        boolean hasPending = false;
        for (int i = 0; i < appCount; i++) {
            Application app = applications[i];
            Tenant appTenant = app.getTenant();
            if (appTenant != null && appTenant.getUsername().equals(getCurrentUsername())
                    && app.getStatus().equalsIgnoreCase("Pending")) {
                System.out.printf("| %-8s | %-20s | %-8s | %-8s |%n",
                        app.getApplicationID(),
                        app.getApplicationType(),
                        app.getProperty() != null ? app.getProperty().getPropertyId() : "N/A",
                        app.getStatus());
                hasPending = true;
            }
        }
        System.out.println("+----------+----------------------+----------+----------+");

        if (!hasPending) {
            System.out.println("  No pending applications to cancel.");
            waitEnter();
            return;
        }
        System.out.println("  Only Pending applications can be cancelled.");
        System.out.println();

        String targetID = readAppID("Enter Application ID to cancel (or 0 to go back): ");
        if (targetID.equals("0")) return;

        for (int i = 0; i < appCount; i++) {
            Application app = applications[i];
            Tenant appTenant = app.getTenant();
            if (app.getApplicationID().equalsIgnoreCase(targetID)
                    && appTenant != null && appTenant.getUsername().equals(getCurrentUsername())) {

                if (!app.getStatus().equalsIgnoreCase("Pending")) {
                    printError("Only Pending applications can be cancelled.");
                    waitEnter();
                    return;
                }

                clearScreen();
                printBoxHeader("CONFIRM CANCELLATION");
                app.displaySummary();
                System.out.println();
                printBoxDivider();

                System.out.print("  Are you sure? (Y/N): ");
                String confirm = scn.nextLine().trim().toUpperCase();
                clearScreen();

                if (confirm.equals("Y")) {
                    app.setStatus("Cancelled");
                    printBoxHeader("CANCELLED");
                    System.out.printf("| %-50s|%n", " Application : " + targetID);
                    System.out.printf("| %-50s|%n", " New Status  : Cancelled");
                    printBoxBottom();
                } else {
                    printBoxHeader("NOT CANCELLED");
                    System.out.printf("| %-50s|%n", " No changes were made.");
                    printBoxBottom();
                }
                waitEnter();
                return;
            }
        }
        printError("Application not found.");
        waitEnter();
    }

    /*
    =============================================================
    AGENT FUNCTIONS
    =============================================================
    */

    // ========== Step 17: View pending applications ==========
    public void viewPendingApplications() {
        if (currentUser == null) { System.out.println("No user logged in!"); return; }
        clearScreen();
        printBoxHeader("PENDING APPLICATIONS");

        System.out.println("+----------+-----------+----------------------+----------+");
        System.out.printf( "| %-8s | %-9s | %-20s | %-8s |%n", "App ID", "Tenant", "Type", "Property");
        System.out.println("+----------+-----------+----------------------+----------+");

        boolean found = false;
        for (int i = 0; i < appCount; i++) {
            Application app = applications[i];
            if (app.getStatus().equalsIgnoreCase("Pending")) {
                Tenant tenant = app.getTenant();
                System.out.printf("| %-8s | %-9s | %-20s | %-8s |%n",
                        app.getApplicationID(),
                        tenant != null ? tenant.getUsername() : "Unknown",
                        app.getApplicationType(),
                        app.getProperty() != null ? app.getProperty().getPropertyId() : "N/A");
                found = true;
            }
        }
        System.out.println("+----------+-----------+----------------------+----------+");

        if (!found) System.out.println("  No pending applications found.");

        System.out.println();
        printBoxDivider();
        System.out.println("|  0. Back to Menu                                  |");
        printBoxBottom();
        readInt("Enter 0 to go back: ", 0, 0);
    }

    // ========== Step 18: Agent approve/reject application ==========
    public void approveRejectApplication() {
        if (currentUser == null) { System.out.println("No user logged in!"); return; }
        clearScreen();
        printBoxHeader("REVIEW APPLICATION");

        System.out.println("+----------+----------------------+----------+----------+");
        System.out.printf( "| %-8s | %-20s | %-8s | %-8s |%n", "App ID", "Type", "Property", "Status");
        System.out.println("+----------+----------------------+----------+----------+");

        boolean hasPending = false;
        for (int i = 0; i < appCount; i++) {
            Application app = applications[i];
            if (app.getStatus().equalsIgnoreCase("Pending")) {
                System.out.printf("| %-8s | %-20s | %-8s | %-8s |%n",
                        app.getApplicationID(),
                        app.getApplicationType(),
                        app.getProperty() != null ? app.getProperty().getPropertyId() : "N/A",
                        app.getStatus());
                hasPending = true;
            }
        }
        System.out.println("+----------+----------------------+----------+----------+");

        if (!hasPending) {
            System.out.println("  No pending applications.");
            waitEnter();
            return;
        }
        System.out.println();

        String targetID = readAppID("Enter Application ID (or 0 to go back): ");
        if (targetID.equals("0")) return;

        Application target = null;
        for (int i = 0; i < appCount; i++) {
            if (applications[i].getApplicationID().equalsIgnoreCase(targetID)) {
                target = applications[i];
                break;
            }
        }

        if (target == null || !target.getStatus().equalsIgnoreCase("Pending")) {
            System.out.println("[!] Application not found or already reviewed.");
            waitEnter();
            return;
        }

        clearScreen();
        printBoxHeader("REVIEWING: " + targetID);
        target.displaySummary();
        System.out.println();
        printBoxDivider();
        System.out.println("|  1. Approve                                       |");
        System.out.println("|  2. Reject                                        |");
        System.out.println("|  0. Back (No Change)                              |");
        printBoxBottom();

        int decision = readInt("Enter your decision: ", 0, 2);
        clearScreen();

        if (decision == 1) {
            
            if (target instanceof RentalApplication && leaseManager != null) {
                RentalApplication rentalApp = (RentalApplication) target;
                System.out.println("\n📝 Creating lease agreement...");
                
                boolean leaseCreated = false;
                
                // 添加重试循环
                while (!leaseCreated) {
                    try {
                        System.out.print("Enter Lease Start Date (YYYY-MM-DD): ");
                        LocalDate startDate = LocalDate.parse(scn.nextLine().trim());
                        
                        System.out.print("Enter Lease End Date (YYYY-MM-DD): ");
                        LocalDate endDate = LocalDate.parse(scn.nextLine().trim());
                        
                        System.out.print("Enter Deposit Amount: $");
                        double deposit = Double.parseDouble(scn.nextLine().trim());
                        
                        System.out.print("Enter Late Fee Amount: $");
                        double lateFee = Double.parseDouble(scn.nextLine().trim());
                        
                        System.out.print("Enter Grace Period (days): ");
                        int gracePeriod = Integer.parseInt(scn.nextLine().trim());
                        
                        Agent agent = (currentUser instanceof Agent) ? (Agent) currentUser : null;
                        Property property = rentalApp.getProperty();
                        Tenant tenant = rentalApp.getTenant();
                        
                        Lease newLease = leaseManager.createLease(property, tenant, agent,
                                startDate, endDate, property.getListingPrice(), 
                                deposit, lateFee, gracePeriod);
                        
                        if (newLease != null) {
                            target.setStatus("Approved");
                            leaseCreated = true;
                            printBoxHeader("APPLICATION APPROVED");
                            System.out.printf("| %-50s|%n", " Application : " + targetID + " - Approved");
                            printBoxBottom();
                            System.out.println("\nLease created successfully!");
                            System.out.println(newLease);
                        } else {
                            System.out.println("\nFailed to create lease.");
                            System.out.print("Try again? (y/n): ");
                            if (!scn.nextLine().trim().equalsIgnoreCase("y")) {
                                System.out.println("Lease creation cancelled. Application remains Pending.");
                                break;
                            }
                        }
                        
                    } catch (Exception e) {
                        System.out.println("Invalid input: " + e.getMessage());
                        System.out.print("Try again? (y/n): ");
                        if (!scn.nextLine().trim().equalsIgnoreCase("y")) {
                            System.out.println("Lease creation cancelled. Application remains Pending.");
                            break;
                        }
                    }
                }
                
                if (!leaseCreated) {
                    waitEnter();
                    return;
                }
                
            } else {
                target.setStatus("Approved");
                printBoxHeader("APPLICATION APPROVED");
                System.out.printf("| %-50s|%n", " Application : " + targetID + " - Approved");
                printBoxBottom();
            }
            
        } else if (decision == 2) {
            target.setStatus("Rejected");
            printBoxHeader("APPLICATION REJECTED");
            System.out.printf("| %-50s|%n", " Application : " + targetID + " - Rejected");
            printBoxBottom();
        } else {
            printBoxHeader("NO CHANGE");
            System.out.printf("| %-50s|%n", " Decision cancelled. No changes made.");
            printBoxBottom();
        }
        waitEnter();
    }

    /*
    ======================================================================
    ADMIN FUNCTIONS
    ======================================================================
    */

    // ========== Step 19: View all applications (Admin) ==========
    public void adminViewAllApplications() {
        if (currentUser == null) { System.out.println("No user logged in!"); return; }
        clearScreen();
        printBoxHeader("ALL APPLICATIONS");

        System.out.println("+----------+---------+--------------------+----------+----------+");
        System.out.printf( "| %-8s | %-7s | %-18s | %-8s | %-8s |%n", "App ID", "Tenant", "Type", "Property", "Status");
        System.out.println("+----------+---------+--------------------+----------+----------+");

        if (appCount == 0) {
            System.out.println("  No applications in the system.");
        } else {
            for (int i = 0; i < appCount; i++) {
                Application app = applications[i];
                Tenant tenant = app.getTenant();
                System.out.printf("| %-8s | %-7s | %-18s | %-8s | %-8s |%n",
                        app.getApplicationID(),
                        tenant != null ? tenant.getUsername() : "Unknown",
                        app.getApplicationType(),
                        app.getProperty() != null ? app.getProperty().getPropertyId() : "N/A",
                        app.getStatus());
            }
        }

        System.out.println("+----------+---------+--------------------+----------+----------+");
        System.out.println();
        printBoxDivider();
        System.out.println("|  0. Back to Menu                                  |");
        printBoxBottom();
        readInt("Enter 0 to go back: ", 0, 0);
        clearScreen();
    }

    // ========== Step 20: Filter by status (Admin) ==========
    public void adminFilterByStatus() {
        if (currentUser == null) { System.out.println("No user logged in!"); return; }
        while (true) {
            clearScreen();
            printBoxHeader("FILTER BY STATUS");
            System.out.println("|  1. Pending                                       |");
            System.out.println("|  2. Approved                                      |");
            System.out.println("|  3. Rejected                                      |");
            System.out.println("|  4. Cancelled                                     |");
            System.out.println("|                                                   |");
            System.out.println("|  0. Back                                          |");
            printBoxBottom();

            int choice = readInt("Select status: ", 0, 4);
            if (choice == 0) return;

            String status;
            switch (choice) {
                case 1: status = "Pending";   break;
                case 2: status = "Approved";  break;
                case 3: status = "Rejected";  break;
                case 4: status = "Cancelled"; break;
                default: continue;
            }
            viewAllApplicationsByStatus(status);
            return;
        }
    }

    // ========== Step 21: View applications by status ==========
    public void viewAllApplicationsByStatus(String status) {
        clearScreen();
        printBoxHeader("APPLICATIONS - " + status.toUpperCase());

        System.out.println("+----------+-----------+----------------------+----------+");
        System.out.printf( "| %-8s | %-9s | %-20s | %-8s |%n", "App ID", "Tenant", "Type", "Property");
        System.out.println("+----------+-----------+----------------------+----------+");

        boolean found = false;
        for (int i = 0; i < appCount; i++) {
            Application app = applications[i];
            if (app.getStatus().equalsIgnoreCase(status)) {
                Tenant tenant = app.getTenant();
                System.out.printf("| %-8s | %-9s | %-20s | %-8s |%n",
                        app.getApplicationID(),
                        tenant != null ? tenant.getUsername() : "Unknown",
                        app.getApplicationType(),
                        app.getProperty() != null ? app.getProperty().getPropertyId() : "N/A");
                found = true;
            }
        }
        System.out.println("+----------+-----------+----------------------+----------+");

        if (!found) System.out.println("  No " + status + " applications found.");

        System.out.println();
        printBoxDivider();
        System.out.println("|  0. Back to Menu                                  |");
        printBoxBottom();
        readInt("Enter 0 to go back: ", 0, 0);
    }

    // ========== Step 22: System summary (Admin) ==========
    public void adminSystemSummary() {
        if (currentUser == null) { System.out.println("No user logged in!"); return; }
        clearScreen();
        printBoxHeader("SYSTEM SUMMARY");

        int pending = 0, approved = 0, rejected = 0, cancelled = 0;
        int viewingCount = 0, rentalCount = 0;

        for (int i = 0; i < appCount; i++) {
            switch (applications[i].getStatus()) {
                case "Pending":   pending++;   break;
                case "Approved":  approved++;  break;
                case "Rejected":  rejected++;  break;
                case "Cancelled": cancelled++; break;
            }
            if (applications[i] instanceof ViewingRequest)  viewingCount++;
            if (applications[i] instanceof RentalApplication) rentalCount++;
        }

        int propCount = propManager.getPropertyCount();
        int availableProps = 0;
        Property[] allProps = propManager.getAllProperties();
        for (int i = 0; i < propCount; i++) {
            if (allProps[i] != null && allProps[i].getStatus().equalsIgnoreCase("Available")) availableProps++;
        }

        System.out.printf("| %-50s|%n", " -- PROPERTIES --");
        System.out.printf("| %-50s|%n", " Total Properties  : " + propCount);
        System.out.printf("| %-50s|%n", " Available         : " + availableProps);
        System.out.printf("| %-50s|%n", " Rented / Sold     : " + (propCount - availableProps));
        System.out.printf("| %-50s|%n", "");
        System.out.printf("| %-50s|%n", " -- APPLICATIONS --");
        System.out.printf("| %-50s|%n", " Total             : " + appCount);
        System.out.printf("| %-50s|%n", " Viewing Requests  : " + viewingCount);
        System.out.printf("| %-50s|%n", " Rental Apps       : " + rentalCount);
        System.out.printf("| %-50s|%n", "");
        System.out.printf("| %-50s|%n", " -- STATUS BREAKDOWN --");
        System.out.printf("| %-50s|%n", " Pending    : " + pending);
        System.out.printf("| %-50s|%n", " Approved   : " + approved);
        System.out.printf("| %-50s|%n", " Rejected   : " + rejected);
        System.out.printf("| %-50s|%n", " Cancelled  : " + cancelled);
        printBoxDivider();
        System.out.println("|  0. Back to Menu                                  |");
        printBoxBottom();
        readInt("Enter 0 to go back: ", 0, 0);
        clearScreen();
    }

    /*
    =========================================================
    HELPER METHODS
    =========================================================
    */

    // ========== Step 23: Display property list ==========
    private void displayProperties(Property[] list, int count, String title) {
        clearScreen();
        printBoxHeader("SEARCH RESULTS - " + title);

        if (count == 0) {
            System.out.println("  No properties found.");
            System.out.println();
            printBoxDivider();
            System.out.println("|  0. Back to Menu                                  |");
            printBoxBottom();
            readInt("Enter 0 to go back: ", 0, 0);
            return;
        }

        System.out.println("+--------+--------------------------------+-----------+------------+----------+");
        System.out.printf( "| %-6s | %-30s | %-9s | %-10s | %-8s |%n", "ID", "Location", "Price(RM)", "Size(sqft)", "Type");
        System.out.println("+--------+--------------------------------+-----------+------------+----------+");

        for (int i = 0; i < count; i++) {
            if (list[i] != null) {
                String type = "";
                if (list[i] instanceof Residential) type = ((Residential) list[i]).getResType();
                else if (list[i] instanceof Commercial) type = ((Commercial) list[i]).getComType();
                System.out.printf("| %-6s | %-30s | %-9.2f | %-10d | %-8s |%n",
                        list[i].getPropertyId(), list[i].getLocation(),
                        list[i].getListingPrice(), list[i].getSquareFootage(), type);
            }
        }

        System.out.println("+--------+--------------------------------+-----------+------------+----------+");
        System.out.println("  Total: " + count + " property(ies)");
        System.out.println();
        printBoxDivider();
        System.out.println("|  0. Back to Menu                                  |");
        printBoxBottom();
        readInt("Enter 0 to go back: ", 0, 0);
    }

    // Returns true = Search Again, false = Back to Menu
    private boolean displayPropertiesWithTypeBack(Property[] list, int count, String title) {
        clearScreen();
        printBoxHeader("SEARCH RESULTS - " + title);

        if (count == 0) {
            System.out.println("  No properties found.");
        } else {
            System.out.println("+--------+--------------------------------+-----------+------------+----------+");
            System.out.printf( "| %-6s | %-30s | %-9s | %-10s | %-8s |%n", "ID", "Location", "Price(RM)", "Size(sqft)", "Type");
            System.out.println("+--------+--------------------------------+-----------+------------+----------+");
            for (int i = 0; i < count; i++) {
                if (list[i] != null) {
                    String type = "";
                    if (list[i] instanceof Residential) type = ((Residential) list[i]).getResType();
                    else if (list[i] instanceof Commercial) type = ((Commercial) list[i]).getComType();
                    System.out.printf("| %-6s | %-30s | %-9.2f | %-10d | %-8s |%n",
                            list[i].getPropertyId(), list[i].getLocation(),
                            list[i].getListingPrice(), list[i].getSquareFootage(), type);
                }
            }
            System.out.println("+--------+--------------------------------+-----------+------------+----------+");
            System.out.println("  Total: " + count + " property(ies)");
        }

        System.out.println();
        printBoxDivider();
        System.out.println("|  1. Search by Type Again                          |");
        System.out.println("|  0. Back to Main Menu                             |");
        printBoxBottom();
        int back = readInt("Enter your choice: ", 0, 1);
        clearScreen();
        return back == 1;
    }

    // ========== Step 24: Sort by price ascending ==========
    private void sortByPrice(Property[] list, int count) {
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - i - 1; j++) {
                if (list[j] != null && list[j + 1] != null) {
                    if (list[j].getListingPrice() > list[j + 1].getListingPrice()) {
                        Property temp = list[j];
                        list[j] = list[j + 1];
                        list[j + 1] = temp;
                    }
                }
            }
        }
    }

    // ========== Step 25: Find property by ID ==========
    private Property findPropertyByID(String id) {
        Property[] allProps = propManager.getAllProperties();
        int propCount = propManager.getPropertyCount();
        for (int i = 0; i < propCount; i++) {
            if (allProps[i] != null && allProps[i].getPropertyId().equalsIgnoreCase(id)) {
                return allProps[i];
            }
        }
        return null;
    }

    /*
    =========================================================
    UI / INPUT METHODS
    =========================================================
    */

    // ========== Step 26: Clear screen ==========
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

    // ========== Step 27: readInt — re-prompts in-place if invalid ==========
    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(scn.nextLine());
                if (value >= min && value <= max) return value;
                System.out.printf("  [!] Please enter a number between %d and %d.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("  [!] Invalid input. Please enter a number.");
            }
        }
    }

    // ========== Step 28: readDouble ==========
    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = Double.parseDouble(scn.nextLine().trim());
                if (value > 0) return value;
                System.out.println("  [!] Must be positive.");
            } catch (Exception e) {
                System.out.println("  [!] Invalid number.");
            }
        }
    }

    // ========== Step 29: readAppID — accepts string IDs like "VR001" ==========
    private String readAppID(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scn.nextLine().trim().toUpperCase();
            if (!input.isEmpty()) return input;
            System.out.println("  [!] Input cannot be empty.");
        }
    }

    // ========== Step 30: readDate — loops until DD/MM/YYYY entered ==========
    private String readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scn.nextLine().trim();
            if (isValidDate(input)) return input;
            System.out.println("  [!] Invalid date. Please use DD/MM/YYYY (e.g. 25/12/2026).");
        }
    }

    // ========== Step 31: isValidDate — validates DD/MM/YYYY format ==========
    private boolean isValidDate(String date) {
        if (!Pattern.matches("\\d{2}/\\d{2}/\\d{4}", date)) return false;
        try {
            int day   = Integer.parseInt(date.substring(0, 2));
            int month = Integer.parseInt(date.substring(3, 5));
            int year  = Integer.parseInt(date.substring(6, 10));
            if (month < 1 || month > 12) return false;
            if (day < 1 || day > 31)     return false;
            if (year < 2025)             return false;
            LocalDate.of(year, month, day);
            return true;
        } catch (java.time.DateTimeException | NumberFormatException e) {
            return false;
        }
    }

    // ========== Step 32: readTime — loops until HH:MM AM/PM entered ==========
    private String readTime(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scn.nextLine().trim();
            if (isValidTime(input)) return input;
            System.out.println("  [!] Invalid time. Please use HH:MM AM or HH:MM PM (e.g. 10:00 AM).");
        }
    }

    // ========== Step 33: isValidTime — validates HH:MM AM/PM format ==========
    private boolean isValidTime(String time) {
        if (!Pattern.matches("^\\d{1,2}:\\d{2}\\s?(AM|PM|am|pm)$", time)) return false;
        try {
            String[] parts = time.split(":");
            int hour   = Integer.parseInt(parts[0].trim());
            int minute = Integer.parseInt(parts[1].substring(0, 2).trim());
            if (hour < 1 || hour > 12)   return false;
            if (minute < 0 || minute > 59) return false;
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ========== Step 34: printError ==========
    private void printError(String message) {
        System.out.println("\n  [!] " + message);
    }

    // ========== Step 35: waitEnter ==========
    private void waitEnter() {
        System.out.println("\nPress Enter to back Menu...");
        scn.nextLine();
        clearScreen();
    }

    // ========== Step 36–38: Box drawing UI helpers ==========
    private void printBoxHeader(String title) {
        String border = "+---- " + title + " ";
        while (border.length() < 52) border += "-";
        border += "+";
        System.out.println();
        System.out.println(border);
    }

    private void printBoxDivider() {
        System.out.println("+---------------------------------------------------+");
    }

    private void printBoxBottom() {
        System.out.println("+---------------------------------------------------+");
    }
}
