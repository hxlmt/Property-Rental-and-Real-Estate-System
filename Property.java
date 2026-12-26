package models;
/* SIOW PEI EN
 */
public class Property {
    protected String propertyId;
    private String title;
    private String category;
    private String description;
    private int numOfRooms;
    private int numOfBathrooms;
    private String location;
    private double listingPrice;
    private int squareFootage;
    private String status;
    private String landlordUsername;
    private Landlord landlord;
    private static int propertyCounter = 1;  // Add counter for property IDs
    private String addedByAgent;

    public Property(String title, String category, String description, int numOfRooms,
    int numOfBathrooms, String location, double listingPrice, int squareFootage, String landlordUsername) {
        this.title = title;
        this.category = category;
        this.description = description;
        this.numOfRooms = numOfRooms;
        this.numOfBathrooms = numOfBathrooms;
        this.location = location;
        this.listingPrice = listingPrice;
        this.squareFootage = squareFootage;
        this.status = "Available";
        this.landlordUsername = landlordUsername;
        this.landlord = null;
    }
    
    // Method to generate property ID (called by subclasses)
    protected void generatePropertyId(String prefix) {
        this.propertyId = prefix + String.format("%03d", propertyCounter);
        propertyCounter++;
    }
    
    // Rest of the getters and setters remain the same...
    public String getPropertyId() { return propertyId; }
    public void setPropertyId(String propertyId) { this.propertyId = propertyId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getNumOfRooms() { return numOfRooms; }
    public void setNumOfRooms(int numOfRooms) { this.numOfRooms = numOfRooms; }
    public int getNumOfBathrooms() { return numOfBathrooms; }
    public void setNumOfBathrooms(int numOfBathrooms) { this.numOfBathrooms = numOfBathrooms; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public double getListingPrice() { return listingPrice; }
    public void setListingPrice(double listingPrice) { this.listingPrice = listingPrice; }
    public int getSquareFootage() { return squareFootage; }
    public void setSquareFootage(int squareFootage) { this.squareFootage = squareFootage; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getLandlordUsername() { return landlordUsername; }
    public void setLandlordUsername(String landlordUsername) { this.landlordUsername = landlordUsername; }
    public Landlord getLandlord() { return landlord; }
    public void setLandlord(Landlord landlord) { 
        this.landlord = landlord;
        if (landlord != null) {
            this.landlordUsername = landlord.getUsername();
        }
    }
    public String getLandlordName() {
        return landlord != null ? landlord.getName() : landlordUsername;
    }

    public String getAddedByAgent() {
        return addedByAgent;
    }
    
    public void setAddedByAgent(String addedByAgent) {
        this.addedByAgent = addedByAgent;
    }
    
    public boolean belongsToLandlord(String username) {
        return landlordUsername != null && landlordUsername.equals(username);
    }

    @Override
    public String toString() {
        String landlordDisplay = landlord != null ? landlord.getName() + " (" + landlordUsername + ")" : landlordUsername;
        
        return String.format(
            "\n" + "-".repeat(56) + "\n" +
            "  PROPERTY ID: %s\n" +
            "-".repeat(56) + "\n" +
            "  Title      : %s\n" +
            "  Category   : %s\n" +
            "  Location   : %s\n" +
            "  Price      : $%.2f\n" +
            "  Area       : %d sq ft\n" +
            "  Rooms      : %d\n" +
            "  Bathrooms  : %d\n" +
            "  Status     : %s\n" +
            "  Landlord   : %s\n" +
            "  Description: %s\n" +
            "-".repeat(56),
            propertyId, title, category, location, listingPrice, 
            squareFootage, numOfRooms, numOfBathrooms, status, landlordDisplay, description);
    }
}