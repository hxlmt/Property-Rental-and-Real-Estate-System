package models;
/* SIOW PEI EN
 */
public class Commercial extends Property {
    private String comType;
    private static int comCounter = 1;
    
    public Commercial(String title, String description, int numOfRooms, int numOfBathrooms,
    String location, double listingPrice, int squareFootage, String comType, String landlordUsername) {
        super(title, "Commercial", description, numOfRooms, numOfBathrooms, location, listingPrice, squareFootage, landlordUsername);
        generatePropertyId("COM");
        this.comType = comType;
    }
    
    public String getComType() {
        return comType;
    }

    public void setComType(String comType) {
        this.comType = comType;
    }

    public static int getComCounter() {
        return comCounter;
    }

    @Override
    public String toString() {
        return super.toString() + String.format("\n  Type       : %s\n" + "-".repeat(56), comType);
    }
}