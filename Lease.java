package models;
/* PAH YAN HAN
 */
import java.time.LocalDate;

public class Lease {

    private static int leaseCounter = 2026000;

    private String    leaseId;
    private Property  property;
    private Landlord  landlord;
    private Tenant    tenant;
    private Agent     agent;
    private LocalDate startDate;
    private LocalDate endDate;
    private double    monthlyRent;
    private double    depositAmount;
    private double    lateFeeAmount;
    private int       gracePeriodDays;
    private String    status;          // ACTIVE, EXPIRED, TERMINATED

    // Constructor with all objects
    // In Lease constructor, update the landlord assignment:
public Lease(Property property, Landlord landlord, Tenant tenant, Agent agent,
             LocalDate startDate, LocalDate endDate,
             double monthlyRent, double depositAmount,
             double lateFeeAmount, int gracePeriodDays) {

    leaseCounter++;
    this.leaseId          = "RA-" + leaseCounter;
    this.property         = property;
    // Get landlord from property if not provided
    if (landlord != null) {
        this.landlord = landlord;
    } else if (property != null && property.getLandlord() != null) {
        this.landlord = property.getLandlord();
    } else if (property != null && property.getLandlordUsername() != null) {
        this.landlord = new Landlord(property.getLandlordUsername(), "", "", "", "");
    } else {
        this.landlord = null;
    }
    this.tenant           = tenant;
    this.agent            = agent;
    this.startDate        = startDate;
    this.endDate          = endDate;
    this.monthlyRent      = monthlyRent;
    this.depositAmount    = depositAmount;
    this.lateFeeAmount    = lateFeeAmount;
    this.gracePeriodDays  = gracePeriodDays;
    this.status           = "ACTIVE";
    
    if (property != null) {
        property.setStatus("Rented");
    }
}

    // Getters
    public String    getLeaseId()         { return leaseId; }
    public Property  getProperty()        { return property; }
    public Landlord  getLandlord()        { return landlord; }
    public Tenant    getTenant()          { return tenant; }
    public Agent     getAgent()           { return agent; }
    public LocalDate getStartDate()       { return startDate; }
    public LocalDate getEndDate()         { return endDate; }
    public double    getMonthlyRent()     { return monthlyRent; }
    public double    getDepositAmount()   { return depositAmount; }
    public double    getLateFeeAmount()   { return lateFeeAmount; }
    public int       getGracePeriodDays() { return gracePeriodDays; }
    public String    getStatus()          { return status; }
    
    // Convenience getters for display
    public String getPropertyId()      { return property != null ? property.getPropertyId() : null; }
    public String getPropertyName()    { return property != null ? property.getTitle() : null; }
    public String getPropertyAddress() { return property != null ? property.getLocation() : null; }
    public String getPropertyType()    { return property != null ? property.getCategory() : null; }
    public String getTenantName()      { return tenant != null ? tenant.getName() : null; }
    public String getTenantUsername()  { return tenant != null ? tenant.getUsername() : null; }
    public String getLandlordName()    { return landlord != null ? landlord.getName() : null; }
    public String getAgentName()       { return agent != null ? agent.getName() : null; }

    // Setters
    public void setStatus(String status)             { this.status = status; }
    public void setMonthlyRent(double monthlyRent)   { this.monthlyRent = monthlyRent; }

    // Utility methods
    public long getLeaseDurationMonths() {
        long months = 0;
        while (!startDate.plusMonths(months).isAfter(endDate)) months++;
        return months;
    }

    public double getTotalLeaseValue() {
        return monthlyRent * getLeaseDurationMonths();
    }

    public void checkAndUpdateStatus() {
        if ("TERMINATED".equals(status)) return;
        LocalDate today = LocalDate.now();
        if (isActiveOn(today)) {
            this.status = "ACTIVE";
        } else if (today.isAfter(endDate)) {
            this.status = "EXPIRED";
        }
    }

    public LocalDate getNextPaymentDate() {
        if ("TERMINATED".equals(status)) return null;
        LocalDate today = LocalDate.now();

        if (today.isBefore(startDate)) {
            return startDate;
        }
        int month = 0;
        LocalDate due = startDate;
        while (due.isBefore(today)) {
            due = startDate.plusMonths(++month);
        }
        if (due.isAfter(endDate)) {
            return null;
        }
        return due;
    }

    public boolean isActiveOn(LocalDate date) {
        if (date == null || "TERMINATED".equals(status)) {
            return false;
        }
        return !date.isBefore(startDate) && !date.isAfter(endDate);
    }

    // toString - Rental Agreement style
    public String toString() {
        String line = "+-----------------------------------------------------------------------------+";
        
        StringBuilder sb = new StringBuilder();
        sb.append("\n");
        sb.append("+============================================================================+\n");
        sb.append(String.format("| Agreement #: %-30s Date: %-16s         |\n", leaseId, LocalDate.now()));
        sb.append(String.format("| Status: %-20s            Type: Residential Lease            |\n", "[" + status + "]"));
        sb.append("+============================================================================+\n");

        sb.append("\n" + line + "\n");
        sb.append("| PROPERTY DETAILS                                                            |\n");
        sb.append(line + "\n");
        sb.append(String.format("| Property : %-65s|\n", getPropertyName()));
        sb.append(String.format("| Address  : %-65s|\n", getPropertyAddress()));
        sb.append(String.format("| Type: %-10s | Size: %-8s sq ft | Bedrooms: %-3d | Bathrooms: %-4d  |\n",
                  getPropertyType(), 
                  property != null ? property.getSquareFootage() : 0,
                  property != null ? property.getNumOfRooms() : 0,
                  property != null ? property.getNumOfBathrooms() : 0));
        sb.append(line + "\n");

        sb.append("\n" + line + "\n");
        sb.append("| PARTIES INVOLVED                                                            |\n");
        sb.append(line + "\n");
        sb.append(String.format("| Landlord : %-65s|\n", getLandlordName()));
        sb.append(String.format("| Tenant   : %-65s|\n", getTenantName()));
        sb.append(String.format("| Agent    : %-65s|\n", getAgentName()));
        sb.append(line + "\n");

        sb.append("\n" + line + "\n");
        sb.append("| LEASE TERMS                                                                 |\n");
        sb.append(line + "\n");
        sb.append(String.format("| Start Date   : %-15s  End Date     : %-24s     |\n", startDate, endDate));
        sb.append(String.format("| Duration     : %-15s  Monthly Rent : $%-23.2f     |\n",
                  getLeaseDurationMonths() + " months", monthlyRent));
        sb.append(String.format("| Deposit      : $%-14.2f  Payment Due  : 1st of each month            |\n", depositAmount));
        sb.append(String.format("| Late Fee     : $%-14.2f  Grace Period : %-5d days                   |\n",
                  lateFeeAmount, gracePeriodDays));
        sb.append(line + "\n");

        return sb.toString();
    }
}



