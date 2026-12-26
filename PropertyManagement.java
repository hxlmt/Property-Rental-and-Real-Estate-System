package models;
/* SIOW PEI EN
 */
import java.util.InputMismatchException;
import java.util.Scanner;

public class PropertyManagement {
    private Property[] propertyList = new Property[100];
    private int propertyCount = 0;
    private Scanner scanner;
    private User currentUser;  // Track current user for permission checks
    private UserService userService; 
    
    public void setScanner(Scanner scanner) {
        this.scanner = scanner;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    public void addProperty() {
        clearScreen();
    if (currentUser == null) {
        System.out.println("\nNo user logged in!");
        return;
    }
    
    // Only Admin, Agent, and Landlord can add properties
    String role = currentUser.getRole();
    if (!role.equals("Admin") && !role.equals("Agent") && !role.equals("Landlord")) {
        System.out.println("\n ERROR: " + role + " cannot add properties!");
        System.out.println("  Only Admin, Agent, or Landlord can add properties.\n");
        return;
    }
    
    System.out.println(String.format(
        "\n╔════════════════════════════════════════╗\n" +
        "║           ADD NEW PROPERTY             ║\n" +
        "╠════════════════════════════════════════╣\n" +
        "║  Property Category:                    ║\n" +
        "║    [1] Residential                     ║\n" +
        "║    [2] Commercial                      ║\n" +
        "║    [3] Back                            ║\n" +
        "╚════════════════════════════════════════╝"));
    int choice = 0;
        while (true) {
            System.out.print("Enter selection: ");
            try {
                choice = scanner.nextInt();
                scanner.nextLine();
                if (choice == 1 || choice == 2) {
                    break;
                    
                } else if (choice==3){
                    return;
                } else {
                    System.out.println("\n ERROR: Invalid selection! Please enter 1 or 2.\n");
                }
            } catch (InputMismatchException e) {
                System.out.println("\n ERROR: Invalid input! Please enter a number (1 or 2).\n");
                scanner.nextLine();
            }
        }
    
    // Determine landlord username and get landlord object
    String landlordUsername;
    Landlord landlord = null;
    String addedByAgent = null;
    
    if (role.equals("Landlord")) {
        // Landlord adding their own property
        landlordUsername = currentUser.getUsername();
        landlord = (Landlord) currentUser;
        System.out.println("\nProperty will be registered under your name: " + currentUser.getName());
        
    } else if (role.equals("Agent")) {
        // Agent adding property for a landlord
        System.out.print("\nEnter Landlord Username: ");
        landlordUsername = scanner.nextLine().trim();
        
        // Verify landlord exists
        if (userService != null) {
            User foundUser = userService.findUserByUsername(landlordUsername);
            if (foundUser != null && foundUser instanceof Landlord) {
                landlord = (Landlord) foundUser;
                System.out.println("Property will be registered under landlord: " + landlord.getName());
            } else {
                System.out.println("Warning: Landlord '" + landlordUsername + "' not found. Property will be added without landlord reference.");
            }
        }
        addedByAgent = currentUser.getUsername();
        System.out.println("Agent assisting: " + currentUser.getName());
        
    } else if (role.equals("Admin")) {
        // Admin adding property for any landlord
        System.out.print("\nEnter Landlord Username (or press Enter for self): ");
        String input = scanner.nextLine().trim();
        
        if (input.isEmpty()) {
            landlordUsername = currentUser.getUsername();
            if (currentUser instanceof Landlord) {
                landlord = (Landlord) currentUser;
            }
            System.out.println("Property will be registered under admin: " + currentUser.getName());
        } else {
            landlordUsername = input;
            if (userService != null) {
                User foundUser = userService.findUserByUsername(landlordUsername);
                if (foundUser != null && foundUser instanceof Landlord) {
                    landlord = (Landlord) foundUser;
                    System.out.println("Property will be registered under landlord: " + landlord.getName());
                } else {
                    System.out.println("Warning: Landlord '" + landlordUsername + "' not found.");
                }
            }
            System.out.println("Admin assisting: " + currentUser.getName());
        }
    } else {
        landlordUsername = currentUser.getUsername();
    }
    
    // Validate landlord username is not empty
    if (landlordUsername == null || landlordUsername.isEmpty()) {
        System.out.println("\nERROR: Landlord username is required!");
        System.out.println("Property addition cancelled.\n");
        return;
    }

    System.out.println("\nPROPERTY DETAILS");
    System.out.println("----------------------------------------");
    System.out.print("Title: ");
    String title = scanner.nextLine();
    while (title.trim().isEmpty()) {
        System.out.print(" Title cannot be empty. Please enter title: ");
        title = scanner.nextLine();
    }

    System.out.print("Description: ");
    String description = scanner.nextLine();
    
    int numOfRooms = 0;
        while (true) {
            System.out.print("Number of Rooms: ");
            try {
                numOfRooms = scanner.nextInt();
                if (numOfRooms >= 0) {
                    break;
                } else {
                    System.out.println(" Number of rooms cannot be negative. Please try again.");
                }
            } catch (InputMismatchException e) {
                System.out.println(" Invalid input! Please enter a valid number.");
                scanner.nextLine();
            }
        }
    scanner.nextLine();

    int numOfBathrooms = 0;
        while (true) {
            System.out.print("Number of Bathrooms: ");
            try {
                numOfBathrooms = scanner.nextInt();
                if (numOfBathrooms >= 0) {
                    break;
                } else {
                    System.out.println(" Number of bathrooms cannot be negative. Please try again.");
                }
            } catch (InputMismatchException e) {
                System.out.println(" Invalid input! Please enter a valid number.");
                scanner.nextLine();
            }
        }
    scanner.nextLine();

    System.out.print("Location: ");
    String location = scanner.nextLine();
    while (location.trim().isEmpty()) {
        System.out.print("Locaiton cannot be empty. Please enter location: ");
        location = scanner.nextLine();
    }

    double listingPrice = 0;
        while (true) {
            System.out.print("Listing Price: RM");
            try {
                listingPrice = scanner.nextDouble();
                if (listingPrice > 0) {
                    break;
                } else {
                    System.out.println("Listing price must be greater than 0. Please try again.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input! Please enter a valid price (e.g., 1500.00).");
                scanner.nextLine();
            }
        }
    scanner.nextLine();

    int squareFootage = 0;
        while (true) {
            System.out.print("Square Footage: ");
            try {
                squareFootage = scanner.nextInt();
                if (squareFootage > 0) {
                    break;
                } else {
                    System.out.println("Square footage must be greater than 0. Please try again.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input! Please enter a valid number.");
                scanner.nextLine();
            }
        }
    scanner.nextLine();
    
    Property newProperty;
    if (choice == 1) {
        System.out.print("\nResidential Type (Apartment/Villa/Condo): ");
        String resType = scanner.nextLine();
        newProperty = new Residential(title, description, numOfRooms, numOfBathrooms, 
                                      location, listingPrice, squareFootage, resType, landlordUsername);
    } else {
        System.out.print("\nCommercial Type (Office/Warehouse/Retail): ");
        String comType = scanner.nextLine();
        newProperty = new Commercial(title, description, numOfRooms, numOfBathrooms, 
                                     location, listingPrice, squareFootage, comType, landlordUsername);
    }
    
    // Set the landlord object reference
    if (landlord != null) {
        newProperty.setLandlord(landlord);
    }
    
    // Track which agent added the property (if applicable)
    if (addedByAgent != null) {
        newProperty.setAddedByAgent(addedByAgent);
    }
    
    propertyList[propertyCount] = newProperty;
    System.out.println("----------------------------------------");
    propertyCount++;
    
    System.out.println(String.format("\nProperty added successfully!"));
    System.out.println(String.format("Property ID: %s", propertyList[propertyCount-1].getPropertyId()));
    
    // Display correct landlord information
    if (landlord != null) {
        System.out.println(String.format("Landlord: %s (%s)", landlord.getName(), landlordUsername));
    } else {
        System.out.println(String.format("Landlord: %s", landlordUsername));
    }
    
    // Display who added the property
    if (role.equals("Agent")) {
        System.out.println(String.format("Added by Agent: %s (%s)", currentUser.getName(), currentUser.getUsername()));
    } else if (role.equals("Admin") && !currentUser.getUsername().equals(landlordUsername)) {
        System.out.println(String.format("Added by Admin: %s on behalf of landlord", currentUser.getName()));
    } else {
        System.out.println(String.format("Added by: %s (%s)", currentUser.getName(), currentUser.getRole()));
    }
    
    System.out.println(String.format("Status: Available\n"));
    waitEnter();
}

    public void viewProperty() {
        clearScreen();
        if (propertyCount == 0) {
            System.out.println("\n No properties available.");
            System.out.println("  Use 'Add Property' to get started.\n");
            return;
        }
        
        // Filter properties based on user role
        String role = currentUser != null ? currentUser.getRole() : "Guest";
        String username = currentUser != null ? currentUser.getUsername() : "";
        
        System.out.println(String.format(
            "\n════════════════════════════════════════════════════════════════════════\n" +
            "  PROPERTY LIST \n" +
            "════════════════════════════════════════════════════════════════════════"));
        
        int displayedCount = 0;
        
        for (int i = 0; i < propertyCount; i++) {
            Property p = propertyList[i];
            
            // Landlord can only see their own properties
            if (role.equals("Landlord")) {
                if (p.belongsToLandlord(username)) {
                    System.out.println(p.toString());
                    displayedCount++;
                }
            } 
            // Admin and Agent can see all properties
            else if (role.equals("Admin") || role.equals("Agent")) {
                System.out.println(p.toString());
                displayedCount++;
            }
            // Tenant can only see available properties
            else if (role.equals("Tenant")) {
                if (p.getStatus().equalsIgnoreCase("Available")) {
                    System.out.println(p.toString());
                    displayedCount++;
                }
            }
        }
        
        if (displayedCount == 0) {
            if (role.equals("Landlord")) {
                System.out.println("\n  You have no properties registered.");
            } else if (role.equals("Tenant")) {
                System.out.println("\n  No available properties found.");
            } else {
                System.out.println("\n  No properties to display.");
            }
        }
        
        System.out.println(String.format(
            "\n════════════════════════════════════════════════════════════════════════\n" +
            "  Displayed %d property%s\n" +
            "════════════════════════════════════════════════════════════════════════\n",
            displayedCount, displayedCount > 1 ? "s" : ""));
        
            waitEnter();
    }

    public void deleteProperty() {
        clearScreen();
        // Filter properties based on user role
        String role = currentUser != null ? currentUser.getRole() : "Guest";
        String username = currentUser != null ? currentUser.getUsername() : "";
        
        System.out.println(String.format(
            "\n════════════════════════════════════════════════════════════════════════\n" +
            "  PROPERTY LIST \n" +
            "════════════════════════════════════════════════════════════════════════"));
        
        int displayedCount = 0;
        
        for (int i = 0; i < propertyCount; i++) {
            Property p = propertyList[i];
            
            // Landlord can only see their own properties
            if (role.equals("Landlord")) {
                if (p.belongsToLandlord(username)) {
                    System.out.println(p.toString());
                    displayedCount++;
                }
            } 
            // Admin and Agent can see all properties
            else if (role.equals("Admin") || role.equals("Agent")) {
                System.out.println(p.toString());
                displayedCount++;
            }
            // Tenant can only see available properties
            else if (role.equals("Tenant")) {
                if (p.getStatus().equalsIgnoreCase("Available")) {
                    System.out.println(p.toString());
                    displayedCount++;
                }
            }
        }
        
        if (displayedCount == 0) {
            if (role.equals("Landlord")) {
                System.out.println("\n  You have no properties registered.");
            } else if (role.equals("Tenant")) {
                System.out.println("\n  No available properties found.");
            } else {
                System.out.println("\n  No properties to display.");
            }
        }
        while(true){
        System.out.print("Enter Property ID (0 to cancel): ");
        String propertyId = scanner.nextLine();
        if (propertyId.trim().equals("0") || propertyId.trim().isEmpty()) {
            System.out.println("\nDeletion cancelled.\n");
            return;
        }
        
        
        for (int i = 0; i < propertyCount; i++) {
            if (propertyList[i].getPropertyId().equals(propertyId)) {
                // Check permission
                if (!canModifyProperty(propertyList[i])) {
                    System.out.println("\n ERROR: You don't have permission to delete this property!");
                    System.out.println("  Only the property owner, Agent, or Admin can delete properties.\n");
                    return;
                }
                
                for (int j = i; j < propertyCount - 1; j++) {
                    propertyList[j] = propertyList[j + 1];
                }
                propertyCount--;
                propertyList[propertyCount] = null;
                System.out.println("Property deleted successfully");
                waitEnter();
                return;
            }
        }
        System.out.println(" Property not found");
        }
    }

    public void editProperty() {
        clearScreen();
        if (propertyCount == 0) {
            System.out.println("\n No properties available.");
            System.out.println("  Use 'Add Property' to get started.\n");
            return;
        }
        
        // Filter properties based on user role
        String role = currentUser != null ? currentUser.getRole() : "Guest";
        String username = currentUser != null ? currentUser.getUsername() : "";
        
        System.out.println(String.format(
            "\n════════════════════════════════════════════════════════════════════════\n" +
            "  PROPERTY LIST \n" +
            "════════════════════════════════════════════════════════════════════════"));
        
        int displayedCount = 0;
        
        for (int i = 0; i < propertyCount; i++) {
            Property p = propertyList[i];
            
            // Landlord can only see their own properties
            if (role.equals("Landlord")) {
                if (p.belongsToLandlord(username)) {
                    System.out.println(p.toString());
                    displayedCount++;
                }
            } 
            // Admin and Agent can see all properties
            else if (role.equals("Admin") || role.equals("Agent")) {
                System.out.println(p.toString());
                displayedCount++;
            }
            // Tenant can only see available properties
            else if (role.equals("Tenant")) {
                if (p.getStatus().equalsIgnoreCase("Available")) {
                    System.out.println(p.toString());
                    displayedCount++;
                }
            }
        }
        
        if (displayedCount == 0) {
            if (role.equals("Landlord")) {
                System.out.println("\n  You have no properties registered.");
            } else if (role.equals("Tenant")) {
                System.out.println("\n  No available properties found.");
            } else {
                System.out.println("\n  No properties to display.");
            }
        }
        
        System.out.println("\nEDIT PROPERTY");
        System.out.println("----------------------------------------");
        while(true){
        System.out.print("Enter Property ID to edit(0 to cancel): ");
        String id = scanner.nextLine();
        if (id.trim().equals("0") || id.trim().isEmpty()) {
            System.out.println("\nEdit cancelled.\n");
            return;
        }
        System.out.println("----------------------------------------");

        for (int i = 0; i < propertyCount; i++) {
            if (propertyList[i].getPropertyId().equals(id)) {
                
                // Check permission
                if (!canModifyProperty(propertyList[i])) {
                    System.out.println("\nERROR: You don't have permission to edit this property!");
                    System.out.println("Only the property owner, Agent, or Admin can edit properties.\n");
                    return;
                }
                
                Property p = propertyList[i];

                System.out.println(String.format("\nProperty found!\n"));
                
                System.out.println(String.format(
                    "\n════════════════════════════════════════════════════════════════════════\n" +
                    "                         CURRENT DETAILS                            \n" +
                    "════════════════════════════════════════════════════════════════════"));
                System.out.println(p.toString());
                
                System.out.println(String.format(
                    "\n┌────────────────────────────────────────┐\n" +
                    "│        WHAT WOULD YOU LIKE TO EDIT?    │\n" +
                    "├────────────────────────────────────────┤\n" +
                    "│  [1]  Title                            │\n" +
                    "│  [2]  Description                      │\n" +
                    "│  [3]  Number of Rooms                  │\n" +
                    "│  [4]  Number of Bathrooms              │\n" +
                    "│  [5]  Location                         │\n" +
                    "│  [6]  Listing Price                    │\n" +
                    "│  [7]  Square Footage                   │\n" +
                    "│  [8]  Status                           │\n" +
                    "│  [9]  Category                         │\n" +
                    "│  [10] Property Type                    │\n" +
                    "└────────────────────────────────────────┘"));
                int choice = 0;
                while (true) {
                    System.out.print("Enter selection: ");
                    try {
                        choice = scanner.nextInt();
                        scanner.nextLine();
                        if (choice >= 1 && choice <= 10) {
                            break;
                        } else {
                            System.out.println("\n ERROR: Invalid selection! Please enter 1 to 10.\n");
                        }
                    } catch (InputMismatchException e) {
                        System.out.println("\n ERROR: Invalid input! Please enter a number (1 to 10).\n");
                        scanner.nextLine();
                    }
                }

                switch (choice) {
    case 1:  // Title (String)
        System.out.print("New Title: ");
        String newTitle = scanner.nextLine();
        while (newTitle.trim().isEmpty()) {
            System.out.print("Title cannot be empty. Please enter: ");
            newTitle = scanner.nextLine();
        }
        p.setTitle(newTitle);
        break;
    
    case 2:  // Description (String - can be empty)
        System.out.print("New Description: ");
        p.setDescription(scanner.nextLine());
        break;
    
    case 3:  // Number of Rooms (int - positive)
        while (true) {
            System.out.print("New Number of Rooms: ");
            try {
                int newRoom = scanner.nextInt();
                scanner.nextLine();
                if (newRoom >= 0) {
                    p.setNumOfRooms(newRoom);
                    break;
                } else {
                    System.out.println("Number of rooms cannot be negative.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input! Please enter a number.");
                scanner.nextLine();
            }
        }
        break;
    
    case 4:  // Number of Bathrooms (int - positive)
        while (true) {
            System.out.print("New Number of Bathrooms: ");
            try {
                int newBath = scanner.nextInt();
                scanner.nextLine();
                if (newBath >= 0) {
                    p.setNumOfBathrooms(newBath);
                    break;
                } else {
                    System.out.println("Number of bathrooms cannot be negative.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input! Please enter a number.");
                scanner.nextLine();
            }
        }
        break;
    
    case 5:  // Location (String)
        System.out.print("New Location: ");
        String newLocation = scanner.nextLine();
        while (newLocation.trim().isEmpty()) {
            System.out.print("Location cannot be empty. Please enter: ");
            newLocation = scanner.nextLine();
        }
        p.setLocation(newLocation);
        break;
    
    case 6:  // Listing Price (double - positive)
        while (true) {
            System.out.print("New Listing Price: RM");
            try {
                double newPrice = scanner.nextDouble();
                scanner.nextLine();
                if (newPrice > 0) {
                    p.setListingPrice(newPrice);
                    break;
                } else {
                    System.out.println("Price must be greater than 0.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input! Please enter a valid price.");
                scanner.nextLine();
            }
        }
        break;
    
    case 7:  // Square Footage (int - positive)
        while (true) {
            System.out.print("New Square Footage: ");
            try {
                int newSqft = scanner.nextInt();
                scanner.nextLine();
                if (newSqft > 0) {
                    p.setSquareFootage(newSqft);
                    break;
                } else {
                    System.out.println("Square footage must be greater than 0.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input! Please enter a number.");
                scanner.nextLine();
            }
        }
        break;
    
    case 8:  // Status (String - limited options)
        while (true) {
            System.out.print("New Status (Available/Rented): ");
            String newStatus = scanner.nextLine().trim();
            if (newStatus.equalsIgnoreCase("Available") || 
                newStatus.equalsIgnoreCase("Rented")) {
                p.setStatus(newStatus);
                break;
            } else {
                System.out.println("Invalid status. Please enter 'Available' or 'Rented'.");
            }
        }
        break;
    
    case 9:  // Category (special method)
        editCategory(i);
        break;
    
    case 10: // Property Type (special method)
        editType(p);
        break;
}

                System.out.println(String.format("\nProperty updated successfully!\n"));
                waitEnter();
                return;
            }
        }
        System.out.println(String.format("\n ERROR: Property '%s' not found!", id));
        System.out.println("  Please check the Property ID and try again.\n");
        }
    }
          
    // Check if current user can modify a property
    private boolean canModifyProperty(Property property) {
        if (currentUser == null) return false;
        
        String role = currentUser.getRole();
        String username = currentUser.getUsername();
        
        // Admin and Agent can modify any property
        if (role.equals("Admin") || role.equals("Agent")) {
            return true;
        }
        
        // Landlord can only modify their own properties
        if (role.equals("Landlord")) {
            return property.belongsToLandlord(username);
        }
        
        return false;
    }

    public void editCategory(int index) {
        clearScreen();
        Property p = propertyList[index];
        
        // Check permission again
        if (!canModifyProperty(p)) {
            System.out.println("\nERROR: You don't have permission to change category!");
            return;
        }

        System.out.println(String.format(
            "\n┌────────────────────────────────────────┐\n" +
            "│         CHANGE CATEGORY                │\n" +
            "├────────────────────────────────────────┤\n" +
            "│  Change to:                            │\n" +
            "│    [1] Residential                     │\n" +
            "│    [2] Commercial                      │\n" +
            "└────────────────────────────────────────┘"));
       int choice = 0;
                while (true) {
                    System.out.print("Enter selection: ");
                    try {
                        choice = scanner.nextInt();
                        scanner.nextLine();
                        if (choice == 1 || choice == 2) {
                            break;
                        } else {
                            System.out.println("\n ERROR: Invalid selection! Please enter 1 or 2.\n");
                        }
                    } catch (InputMismatchException e) {
                        System.out.println("\n ERROR: Invalid input! Please enter a number (1 or 2).\n");
                        scanner.nextLine();
                    }
                }

        String type = "";
        if (p instanceof Residential) {
            type = ((Residential) p).getResType();
        } else if (p instanceof Commercial) {
            type = ((Commercial) p).getComType();
        }
        
        String landlordUsername = p.getLandlordUsername();
        
        if (choice == 1) {
            propertyList[index] = new Residential(p.getTitle(), p.getDescription(), p.getNumOfRooms(), 
                                                   p.getNumOfBathrooms(), p.getLocation(), p.getListingPrice(), 
                                                   p.getSquareFootage(), type, landlordUsername);
            propertyList[index].setPropertyId(p.getPropertyId()); // Preserve original ID
            System.out.println(String.format("\nCategory changed to Residential"));
        } else {
            propertyList[index] = new Commercial(p.getTitle(), p.getDescription(), p.getNumOfRooms(), 
                                                  p.getNumOfBathrooms(), p.getLocation(), p.getListingPrice(), 
                                                  p.getSquareFootage(), type, landlordUsername);
            propertyList[index].setPropertyId(p.getPropertyId()); // Preserve original ID
            System.out.println(String.format("\nCategory changed to Commercial"));
        }
        waitEnter();
    }

    public void editType(Property p) {
        clearScreen();
        // Check permission
        if (!canModifyProperty(p)) {
            System.out.println("\n ERROR: You don't have permission to edit property type!");
            return;
        }
        
        if (p instanceof Residential) {
            Residential r = (Residential) p;
            System.out.print("New Residential Type (Apartment/Villa/Condo): ");
            r.setResType(scanner.nextLine());
        } else if (p instanceof Commercial) {
            Commercial c = (Commercial) p;
            System.out.print("New Commercial Type (Office/Warehouse/Retail): ");
            c.setComType(scanner.nextLine());
        }
        waitEnter();
    }

    public Property[] getAllProperties() {
        return propertyList;
    }

    public int getPropertyCount() {
        return propertyCount;
    }
    
    // Get properties owned by a specific landlord
    public Property[] getPropertiesByLandlord(String landlordUsername) {
        Property[] result = new Property[propertyCount];
        int count = 0;
        for (int i = 0; i < propertyCount; i++) {
            if (propertyList[i] != null && propertyList[i].belongsToLandlord(landlordUsername)) {
                result[count++] = propertyList[i];
            }
        }
        return result;
    }
    
    // Get available properties for tenants
    public Property[] getAvailableProperties() {
        Property[] result = new Property[propertyCount];
        int count = 0;
        for (int i = 0; i < propertyCount; i++) {
            if (propertyList[i] != null && propertyList[i].getStatus().equalsIgnoreCase("Available")) {
                result[count++] = propertyList[i];
            }
        }
        return result;
    }

    private void clearScreen() {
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

    // Add to PropertyManagement.java
    public void loadSampleProperties() {
        System.out.println("Loading sample properties...");
        
        // John's properties
        propertyList[propertyCount++] = new Residential(
            "Modern Apartment KLCC", 
            "Beautiful 3-bedroom apartment with city view, fully furnished", 
            3, 2, "KLCC, KL", 3500.00, 1200, "Apartment", "john"
        );
        
        propertyList[propertyCount++] = new Residential(
            "Studio Mont Kiara", 
            "Cozy studio apartment near mall, perfect for singles", 
            1, 1, "Mont Kiara, KL", 2000.00, 550, "Apartment", "john"
        );
        
        propertyList[propertyCount++] = new Commercial(
            "Office Space Bangsar", 
            "Prime office location, suitable for startup or small business", 
            5, 2, "Bangsar, KL", 8000.00, 2000, "Office", "john"
        );
        
        // Sarah's properties
        propertyList[propertyCount++] = new Residential(
            "Family Home Subang", 
            "Corner lot with large garden, 5 minutes to LRT station", 
            4, 3, "Subang Jaya, Selangor", 3200.00, 1800, "Apartment", "sarah"
        );
        
        propertyList[propertyCount++] = new Residential(
            "Luxury Condo PJ", 
            "High floor with panoramic view, gym and pool facilities", 
            3, 2, "Petaling Jaya, Selangor", 4200.00, 1350, "Condo", "sarah"
        );
        
        // Mike's properties
        propertyList[propertyCount++] = new Commercial(
            "Warehouse Shah Alam", 
            "Large warehouse with loading bay, 24/7 security", 
            2, 1, "Shah Alam, Selangor", 12000.00, 5000, "Warehouse", "mike"
        );
        
        propertyList[propertyCount++] = new Commercial(
            "Retail Shop Cheras", 
            "Ground floor shop lot, high traffic area", 
            1, 1, "Cheras, KL", 6500.00, 800, "Retail", "mike"
        );
        
        propertyList[propertyCount++] = new Residential(
            "Luxury Villa Damansara", 
            "Spacious villa with garden and private swimming pool", 
            4, 4, "Damansara Heights, KL", 8000.00, 3500, "Villa", "john"
        );
        
        
    }
    private void waitEnter() {
        System.out.println("\nPress Enter to back Menu...");
        scanner.nextLine();
        clearScreen();
    }
}
