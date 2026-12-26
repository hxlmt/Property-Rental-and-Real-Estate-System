package models;
/* SIOW PEI EN
 */
public class Residential extends Property {
    private String resType;
    private static int resCounter = 1;

    public Residential(String title, String description, int numOfRooms, int numOfBathrooms,
            String location, double listingPrice, int squareFootage, String resType, String landlordUsername) {
        super(title, "Residential", description, numOfRooms, numOfBathrooms, location, listingPrice, squareFootage, landlordUsername);
        generatePropertyId("RES");
        this.resType = resType;
    }

    public String getResType() {
        return resType;
    }

    public void setResType(String resType) {
        this.resType = resType;
    }

    public static int getResCounter() {
        return resCounter;
    }

    @Override
    public String toString() {
        return super.toString() + String.format("\n  Type       : %s\n" + "-".repeat(56), resType);
    }
}