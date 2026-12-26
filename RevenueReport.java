package models;
/* SOO HUI XIN
 */
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class RevenueReport {
    private final LocalDate reportDate;
    private final double monthlyRevenue;
    private final double totalOutstanding;
    private final int onTimePaymentsCount;
    private final int latePaymentsCount;

    public RevenueReport(LocalDate reportDate, double monthlyRevenue, double totalOutstanding,
                         int onTimePaymentsCount, int latePaymentsCount) {
        this.reportDate = Objects.requireNonNull(reportDate, "reportDate");
        this.monthlyRevenue = monthlyRevenue;
        this.totalOutstanding = totalOutstanding;
        this.onTimePaymentsCount = onTimePaymentsCount;
        this.latePaymentsCount = latePaymentsCount;
    }

    // Getters
    public LocalDate getReportDate() { return reportDate; }
    public double getMonthlyRevenue() { return monthlyRevenue; }
    public double getTotalOutstanding() { return totalOutstanding; }
    public int getOnTimePaymentsCount() { return onTimePaymentsCount; }
    public int getLatePaymentsCount() { return latePaymentsCount; }
    
    public double getGrossReceivable() { 
        return monthlyRevenue + totalOutstanding; 
    }
    
    public double getCollectionRate() { 
        double gross = getGrossReceivable();
        return gross == 0 ? 0 : (monthlyRevenue / gross) * 100;
    }
    
    public String getMonth() { 
        return reportDate.format(DateTimeFormatter.ofPattern("MMMM yyyy"));
    }
    
    public String getReportId() {
        return "REV-" + reportDate.format(DateTimeFormatter.ofPattern("yyyy-MM"));
    }
    
    public String getStatus() {
        return totalOutstanding > 0 ? "PRELIMINARY" : "FINAL";
    }

    
    @Override
    public String toString() {
        return "Revenue Report for " + getMonth() +
               "\nReport ID: " + getReportId() +
               "\nGenerated: " + reportDate +
               "\nStatus: " + getStatus() +
               "\nTotal Rent Collected: RM " + String.format("%.2f", monthlyRevenue) +
               "\nTotal Outstanding: RM " + String.format("%.2f", totalOutstanding) +
               "\nGross Receivable: RM " + String.format("%.2f", getGrossReceivable()) +
               "\nCollection Rate: " + String.format("%.2f%%", getCollectionRate()) +
               "\nOn-Time Payments: " + onTimePaymentsCount + " tenant(s)" +
               "\nLate/Overdue: " + latePaymentsCount + " tenant(s)";
    }
}