package models;
/* SOO HUI XIN
 */
public class OccupancyReport {
    private final int totalProperties;
    private final int availableCount;
    private final int rentedCount;
   
    public OccupancyReport(int totalProperties, int availableCount, int rentedCount) {
        if (totalProperties < 0 || availableCount < 0 || rentedCount < 0) {
            throw new IllegalArgumentException("Counts must be non-negative.");
        }
        this.totalProperties = totalProperties;
        this.availableCount = availableCount;
        this.rentedCount = rentedCount;
        
    }

    public int getTotalProperties() {
        return totalProperties;
    }

    public int getAvailableCount() {
        return availableCount;
    }

    public int getRentedCount() {
        return rentedCount;
    }

    
    public double getOccupancyRate() {
        if (totalProperties == 0) return 0.0;
        return (double) rentedCount / (double) totalProperties;
    }

    @Override
    public String toString() {
    return "Total Properties: " + totalProperties +
           "\nAvailable Count: " + availableCount +
           "\nRented Count: " + rentedCount +
           
           "\nOccupancy Rate: " + String.format("%.2f%%", getOccupancyRate() * 100.0);
    }

}