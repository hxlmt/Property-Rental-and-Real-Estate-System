package models;
/* PAH YAN HAN
 */
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Payment {

    private static int paymentCounter = 5000;

    private String    paymentId;
    private Lease     lease;           // Reference to Lease object
    private Tenant    tenant;          // Reference to Tenant object
    private int       paymentMonth;    // 1, 2, 3... for month number
    private int       paymentYear;
    private double    amount;
    private double    lateFee;
    private LocalDate dueDate;
    private LocalDate paymentDate;
    private String    status;          // PAID, PENDING, OVERDUE

    // Constructor with objects
    public Payment(Lease lease, Tenant tenant, int paymentMonth, int paymentYear, 
                   double amount, LocalDate dueDate) {
        paymentCounter++;
        this.paymentId    = "PAY" + paymentCounter;
        this.lease        = lease;
        this.tenant       = tenant;
        this.paymentMonth = paymentMonth;
        this.paymentYear  = paymentYear;
        this.amount       = amount;
        this.lateFee      = 0.0;
        this.dueDate      = dueDate;
        this.paymentDate  = null;
        this.status       = "PENDING";
    }

    // Getters
    public String    getPaymentId()      { return paymentId; }
    public Lease     getLease()          { return lease; }
    public String    getLeaseId()        { return lease != null ? lease.getLeaseId() : null; }
    public Tenant    getTenant()         { return tenant; }
    public String    getTenantId()       { return tenant != null ? tenant.getUsername() : null; }
    public String    getTenantName()     { return tenant != null ? tenant.getName() : null; }
    public int       getPaymentMonth()   { return paymentMonth; }
    public int       getPaymentYear()    { return paymentYear; }
    public String    getMonth()          { 
        return LocalDate.of(paymentYear, paymentMonth, 1).format(DateTimeFormatter.ofPattern("MMMM yyyy"));
    }
    public double    getAmount()         { return amount; }
    public double    getLateFee()        { return lateFee; }
    public LocalDate getDueDate()        { return dueDate; }
    public LocalDate getPaymentDate()    { return paymentDate; }
    public String    getStatus()         { return status; }

    // Setters
    public void setStatus(String status)     { this.status = status; }
    public void setLateFee(double fee)       { this.lateFee = fee; }
    public void setPaymentDate(LocalDate date) { this.paymentDate = date; }

    // Total including late fee
    public double getTotalAmountDue() {
        return amount + lateFee;
    }

    // Check if overdue (past due date, still unpaid)
    public boolean isOverdue() {
        return !status.equals("PAID") && isLateOn(LocalDate.now());
    }

    public boolean isLateOn(LocalDate date) {
        int grace = lease != null ? lease.getGracePeriodDays() : 0;
        return date.isAfter(dueDate.plusDays(grace));
    }

    /** Side-effect-free balance for reports, including the agreed late fee. */
    public double getAmountDueOn(LocalDate date) {
        if ("PAID".equals(status)) return 0;
        double fee = lateFee;
        if (isLateOn(date) && lease != null) fee = Math.max(fee, lease.getLateFeeAmount());
        return amount + fee;
    }

    // Apply late fee if overdue
    public void applyLateFee(double fee) {
        if (isOverdue() && lateFee == 0.0) {
            this.lateFee = fee;
            this.status = "OVERDUE";
        }
    }

    // Mark as paid
    public void markAsPaid() {
        if ("PAID".equals(status)) return;
        applyLateFee(lease != null ? lease.getLateFeeAmount() : 0);
        this.paymentDate = LocalDate.now();
        this.status = "PAID";
    }

    // Status label for display
    public String getStatusLabel() {
        switch (status) {
            case "PAID": return "[PAID]";
            case "OVERDUE": return "[OVERDUE]";
            default: return "[PENDING]";
        }
    }
    
    @Override
    public String toString() {
        return String.format("Payment ID: %s | Lease: %s | Month: %s | Amount: $%.2f | Status: %s",
                paymentId, getLeaseId(), getMonth(), amount, getStatusLabel());
    }
}
