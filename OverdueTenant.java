package models;
/* SOO HUI XIN
 */
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class OverdueTenant {
    private final String tenantId;
    private final String tenantName;
    private final String leaseId;
    private final LocalDate dueDate;
    private final double amountDue;
    private final long daysLate;

    // Constructor
    public OverdueTenant(
            String tenantId,
            String tenantName,
            String leaseId,
            LocalDate dueDate,
            double amountDue,
            LocalDate today
    ) {
        this.tenantId = tenantId;
        this.tenantName = tenantName == null ? "(Unknown)" : tenantName;
        this.leaseId = leaseId;
        this.dueDate = dueDate;
        this.amountDue = amountDue;
        this.daysLate = ChronoUnit.DAYS.between(dueDate, today);
    }

    // Getter
    public String getTenantId() {
        return tenantId;
    }

    public String getTenantName() {
        return tenantName;
    }

    public String getLeaseId() {
        return leaseId;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public double getAmountDue() {
        return amountDue;
    }

    public long getDaysLate() {
        return daysLate;
    }

    @Override
    public String toString() {
    return "Tenant ID: " + tenantId +
           "\nTenant Name: " + tenantName +
           "\nLease ID: " + leaseId +
           "\nDue Date: " + dueDate +
           "\nAmount Due: " + String.format("%.2f", amountDue) +
           "\nDays Late: " + daysLate;
    }

}