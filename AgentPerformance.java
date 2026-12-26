package models;
/* SOO HUI XIN
 */
public class AgentPerformance {
    private final String agentUsername;
    private final String agentName;
    private final int listingsCount;
    private final int rentedCount;
    private final int activeLeasesCount;
    private final int overdueCasesCount;
    private final double totalCommission;
    private final double totalRentCollected;

    public AgentPerformance(
            String agentUsername,
            String agentName,
            int listingsCount,
            int rentedCount,
            int activeLeasesCount,
            int overdueCasesCount,
            double totalCommission,
            double totalRentCollected
    ) {
        this.agentUsername = agentUsername;
        this.agentName = agentName == null ? "(Unknown)" : agentName;
        this.listingsCount = listingsCount;
        this.rentedCount = rentedCount;
        this.activeLeasesCount = activeLeasesCount;
        this.overdueCasesCount = overdueCasesCount;
        this.totalCommission = totalCommission;
        this.totalRentCollected = totalRentCollected;
    }

    // Getters
    public String getAgentUsername() { return agentUsername; }
    public String getAgentName() { return agentName; }
    public int getListingsCount() { return listingsCount; }
    public int getRentedCount() { return rentedCount; }
    public int getActiveLeasesCount() { return activeLeasesCount; }
    public int getOverdueCasesCount() { return overdueCasesCount; }
    public double getTotalCommission() { return totalCommission; }
    public double getTotalRentCollected() { return totalRentCollected; }

    @Override
    public String toString() {
        return "Agent Username: " + agentUsername +
            "\nAgent Name: " + agentName +
            "\nListings Count: " + listingsCount +
            "\nRented Count: " + rentedCount +
            "\nActive Leases Count: " + activeLeasesCount +
            "\nOverdue Cases Count: " + overdueCasesCount +
            "\nTotal Rent Collected: RM " + String.format("%.2f", totalRentCollected) +
            "\nTotal Commission (5%): RM " + String.format("%.2f", totalCommission);
    }
}