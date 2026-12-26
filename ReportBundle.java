package models;
/* SOO HUI XIN
 */
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class ReportBundle {
    private final LocalDate generatedOn;
    private final OccupancyReport occupancy;
    private final AgentPerformance[] agentPerformances;
    private final OverdueTenant[] overdueTenants;
    private final RevenueReport revenueReport;

    // Constants
    private static final int TW = 80;
    private static final int FW = TW + 2;

    public ReportBundle(LocalDate generatedOn, OccupancyReport occupancy,
                        AgentPerformance[] agentPerformances, OverdueTenant[] overdueTenants,
                        RevenueReport revenueReport) {
        this.generatedOn = Objects.requireNonNull(generatedOn, "generatedOn");
        this.occupancy = Objects.requireNonNull(occupancy, "occupancy");
        this.agentPerformances = agentPerformances == null ? new AgentPerformance[0] : agentPerformances;
        this.overdueTenants = overdueTenants == null ? new OverdueTenant[0] : overdueTenants;
        this.revenueReport = revenueReport;
    }

    // Getters
    public LocalDate getGeneratedOn() { return generatedOn; }
    public OccupancyReport getOccupancy() { return occupancy; }
    public AgentPerformance[] getAgentPerformances() { return agentPerformances; }
    public OverdueTenant[] getOverdueTenants() { return overdueTenants; }
    public RevenueReport getRevenueReport() { return revenueReport; }

    // Public display methods
    public String toConsoleString(Property[] properties) {
        return buildReport(true, properties);
    }

    public String toExportString() {
        return buildReport(false, null);
    }

    // Individual display methods
    public String getOccupancyReportString(Property[] properties) {
        return buildOccupancyReport(properties, true);
    }

    public String getAgentPerformanceReportString() {
        return buildAgentPerformanceReport(true);
    }

    public String getOverdueReportString() {
        return buildOverdueReport(true);
    }

    public String getRevenueReportString() {
        return buildRevenueReport(true);
    }

    // Core builder method (merge duplicated logic)
    private String buildReport(boolean isConsole, Property[] properties) {
        StringBuilder sb = new StringBuilder();
        
        sb.append(borderLine("top", isConsole)).append("\n");
        sb.append(row("  PROPERTY RENTAL & REAL ESTATE - ALL REPORTS", isConsole)).append("\n");
        sb.append(row("  Generated : " + generatedOn.format(DateTimeFormatter.ISO_DATE), isConsole)).append("\n");
        sb.append(borderLine("bottom", isConsole)).append("\n\n");

        sb.append(buildOccupancyReport(properties, isConsole));
        sb.append(buildAgentPerformanceReport(isConsole));
        sb.append(buildOverdueReport(isConsole));
        sb.append(buildRevenueReport(isConsole));

        return sb.toString();
    }

    private String buildOccupancyReport(Property[] properties, boolean isConsole) {
        StringBuilder sb = new StringBuilder();
        
        String month = generatedOn.format(DateTimeFormatter.ofPattern("MMMM yyyy"));
        String reportId = "OCC-" + generatedOn.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        int total = occupancy.getTotalProperties();
        int avail = occupancy.getAvailableCount();
        int rented = occupancy.getRentedCount();
       
        double occRate = occupancy.getOccupancyRate() * 100.0;
        double vacRate = total == 0 ? 0 : (double) avail / total * 100.0;

        sb.append(borderLine("top", isConsole)).append("\n");
        sb.append(row("  PROPERTY OCCUPANCY REPORT", isConsole)).append("\n");
        sb.append(borderLine("mid", isConsole)).append("\n");
        sb.append(row(String.format("  Report ID : %-20s  Generated : %s", reportId, generatedOn), isConsole)).append("\n");
        sb.append(row(String.format("  Period    : %-20s  Status    : FINAL", month), isConsole)).append("\n");
        sb.append(borderLine("mid", isConsole)).append("\n");
        sb.append(row("  PORTFOLIO SUMMARY", isConsole)).append("\n");
        sb.append(borderLine("divider", isConsole)).append("\n");
        sb.append(row(String.format("  Total Properties  :  %d", total), isConsole)).append("\n");
        sb.append(row(String.format("  Available         :  %-5d  ( %.2f%% )", avail, vacRate), isConsole)).append("\n");
        sb.append(row(String.format("  Rented            :  %-5d  ( %.2f%% )", rented, occRate), isConsole)).append("\n");
        sb.append(borderLine("divider", isConsole)).append("\n");
        sb.append(row(String.format("  Occupancy Rate    :  %.2f%%", occRate), isConsole)).append("\n");
        sb.append(row(String.format("  Vacancy Rate      :  %.2f%%", vacRate), isConsole)).append("\n");

        if (properties != null && isConsole) {
            sb.append(borderLine("mid", isConsole)).append("\n");
            sb.append(row("  PROPERTY LISTING", isConsole)).append("\n");
            sb.append(borderLine("divider", isConsole)).append("\n");
            sb.append(row(String.format("  %-3s  %-28s  %-12s  %-15s  %-9s",
                "No.", "Property Name", "Category", "Location", "Status"), isConsole)).append("\n");
            sb.append(borderLine("divider", isConsole)).append("\n");
            
            int no = 1;
            for (Property p : properties) {
                if (p == null) continue;
                sb.append(row(String.format("  %-3d  %-28s  %-12s  %-15s  %-9s",
                    no++, trimStr(p.getTitle(), 28), trimStr(p.getCategory(), 12),
                    trimStr(p.getLocation(), 15), p.getStatus().toUpperCase()), isConsole)).append("\n");
            }

            // Occupancy by Category
            sb.append(borderLine("mid", isConsole)).append("\n");
            sb.append(row("  OCCUPANCY BY CATEGORY", isConsole)).append("\n");
            sb.append(borderLine("divider", isConsole)).append("\n");
            sb.append(row(String.format("  %-14s  %5s  %6s  %5s  %7s",
                "Category", "Total", "Rented", "Vacant", "Rate"), isConsole)).append("\n");
            sb.append(borderLine("divider", isConsole)).append("\n");

            String[] cats = new String[properties.length];
            int catCount = 0;
            for (Property p : properties) {
                if (p == null || p.getCategory() == null) continue;
                boolean found = false;
                for (int i = 0; i < catCount; i++) {
                    if (cats[i].equalsIgnoreCase(p.getCategory())) { found = true; break; }
                }
                if (!found) cats[catCount++] = p.getCategory();
            }
            for (int i = 0; i < catCount; i++) {
                String cat = cats[i];
                int cTotal = 0, cRented = 0, cVacant = 0;
                for (Property p : properties) {
                    if (p == null || !cat.equalsIgnoreCase(p.getCategory())) continue;
                    cTotal++;
                    String s = p.getStatus().trim().toUpperCase();
                    if (s.equals("RENTED")) cRented++;
                    
                    else if (s.equals("AVAILABLE")) cVacant++;
                }
                double rate = cTotal == 0 ? 0 : (double) cRented / cTotal * 100.0;
                sb.append(row(String.format("  %-14s  %5d  %6d  %5d  %5.1f%%",
                    cat, cTotal, cRented, cVacant, rate), isConsole)).append("\n");
            }
        }
        sb.append(borderLine("bottom", isConsole)).append("\n\n");
        return sb.toString();
    }

    private String buildAgentPerformanceReport(boolean isConsole) {
    StringBuilder sb = new StringBuilder();
    
    String month = generatedOn.format(DateTimeFormatter.ofPattern("MMMM yyyy"));
    String reportId = "AGT-" + generatedOn.format(DateTimeFormatter.ofPattern("yyyy-MM"));
    
    int totalListings = 0, totalRented = 0, totalActive = 0, totalOverdue = 0;
    double totalCommission = 0, totalRentCollected = 0;
    
    for (AgentPerformance a : agentPerformances) {
        totalListings += a.getListingsCount();
        totalRented += a.getRentedCount();
        totalActive += a.getActiveLeasesCount();
        totalOverdue += a.getOverdueCasesCount();
        totalCommission += a.getTotalCommission();
        totalRentCollected += a.getTotalRentCollected();
    }

    sb.append(borderLine("top", isConsole)).append("\n");
    sb.append(row("  AGENT PERFORMANCE REPORT", isConsole)).append("\n");
    sb.append(borderLine("mid", isConsole)).append("\n");
    sb.append(row(String.format("  Report ID : %-20s  Generated  : %s", reportId, generatedOn), isConsole)).append("\n");
    sb.append(row(String.format("  Period    : %-20s  Total Agents: %d", month, agentPerformances.length), isConsole)).append("\n");
    sb.append(borderLine("mid", isConsole)).append("\n");
    sb.append(row("  PERFORMANCE SUMMARY", isConsole)).append("\n");
    sb.append(borderLine("divider", isConsole)).append("\n");
    sb.append(row(String.format("  %-3s  %-14s  %8s  %8s  %8s  %7s  %12s  %14s",
        "No.", "Agent", "Listings", "Rented", "Active", "Overdue", "Rent(RM)", "Commission(RM)"), isConsole)).append("\n");
    sb.append(borderLine("divider", isConsole)).append("\n");
    
    for (int i = 0; i < agentPerformances.length; i++) {
        AgentPerformance a = agentPerformances[i];
        sb.append(row(String.format("  %-3d  %-14s  %8d  %8d  %8d  %7d  %12.2f  %14.2f",
            i + 1, trimTo(a.getAgentName(), 14),
            a.getListingsCount(), 
            a.getRentedCount(),
            a.getActiveLeasesCount(), 
            a.getOverdueCasesCount(),
            a.getTotalRentCollected(), 
            a.getTotalCommission()), isConsole)).append("\n");
    }
    
    sb.append(borderLine("divider", isConsole)).append("\n");
    sb.append(row(String.format("  %-3s  %-14s  %8d  %8d  %8d  %7d  %12.2f  %14.2f",
        "", "TOTAL", totalListings, totalRented, totalActive, totalOverdue, 
        totalRentCollected, totalCommission), isConsole)).append("\n");
    sb.append(borderLine("mid", isConsole)).append("\n");
    sb.append(row("  NOTE:", isConsole)).append("\n");
    sb.append(row("  - Listings: Properties the agent has listed/managed", isConsole)).append("\n");
    sb.append(row("  - Rented: Properties successfully rented out", isConsole)).append("\n");
    sb.append(row("  - Active: Currently active leases", isConsole)).append("\n");
    sb.append(row("  - Overdue: Leases with overdue payments", isConsole)).append("\n");
    sb.append(row("  - Rent: Total rent collected from managed leases", isConsole)).append("\n");
    sb.append(row("  - Commission: 5% of total rent collected", isConsole)).append("\n");

    // Attention section
    boolean hasWarning = false;
    for (AgentPerformance a : agentPerformances) {
        if (a.getOverdueCasesCount() > 0) { hasWarning = true; break; }
    }
    if (hasWarning) {
        sb.append(borderLine("mid", isConsole)).append("\n");
        sb.append(row("  ATTENTION REQUIRED", isConsole)).append("\n");
        sb.append(borderLine("divider", isConsole)).append("\n");
        for (AgentPerformance a : agentPerformances) {
            if (a.getOverdueCasesCount() > 0) {
                sb.append(row(String.format("  ! %-14s has %d overdue case(s) - follow up required",
                    a.getAgentName(), a.getOverdueCasesCount()), isConsole)).append("\n");
            }
        }
    }
    sb.append(borderLine("bottom", isConsole)).append("\n\n");
    return sb.toString();
}

    private String buildOverdueReport(boolean isConsole) {
        StringBuilder sb = new StringBuilder();
        
        String reportId = "OVD-" + generatedOn.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        double totalOwed = 0;
        long maxDays = 0;
        String worst = "-";
        for (OverdueTenant o : overdueTenants) {
            totalOwed += o.getAmountDue();
            if (o.getDaysLate() > maxDays) {
                maxDays = o.getDaysLate();
                worst = o.getTenantName();
            }
        }

        sb.append(borderLine("top", isConsole)).append("\n");
        sb.append(row("  OVERDUE PAYMENT REPORT", isConsole)).append("\n");
        sb.append(borderLine("mid", isConsole)).append("\n");
        sb.append(row(String.format("  Report ID : %-20s  Generated  : %s", reportId, generatedOn), isConsole)).append("\n");
        sb.append(row(String.format("  Status    : %-20s  Total Owed : RM %.2f",
            overdueTenants.length == 0 ? "ALL CLEAR" : "URGENT", totalOwed), isConsole)).append("\n");
        sb.append(borderLine("mid", isConsole)).append("\n");
        sb.append(row("  EXECUTIVE SUMMARY", isConsole)).append("\n");
        sb.append(borderLine("divider", isConsole)).append("\n");
        sb.append(row(String.format("  Total Overdue Tenants  :  %d", overdueTenants.length), isConsole)).append("\n");
        sb.append(row(String.format("  Total Amount Due       :  RM %.2f", totalOwed), isConsole)).append("\n");
        sb.append(row(String.format("  Highest Overdue        :  %s (%d days)", worst, maxDays), isConsole)).append("\n");
        sb.append(borderLine("divider", isConsole)).append("\n");

        if (overdueTenants.length == 0) {
            sb.append(row("  No overdue tenants found. All payments are up to date.", isConsole)).append("\n");
        } else {
            sb.append(row("  OUTSTANDING PAYMENTS", isConsole)).append("\n");
            sb.append(borderLine("divider", isConsole)).append("\n");
            sb.append(row(String.format("  %-3s  %-12s  %-12s  %-12s  %11s  %5s  %-8s",
                "No.", "Tenant", "Lease ID", "Due Date", "Amount(RM)", "Days", "Status"), isConsole)).append("\n");
            sb.append(borderLine("divider", isConsole)).append("\n");
            for (int i = 0; i < overdueTenants.length; i++) {
                OverdueTenant o = overdueTenants[i];
                String status = o.getDaysLate() >= 31 ? "LEGAL" : o.getDaysLate() >= 15 ? "FINAL" : o.getDaysLate() >= 8 ? "WARN" : "REMIND";
                sb.append(row(String.format("  %-3d  %-12s  %-12s  %-12s  %11.2f  %5d  %-8s",
                    i + 1, trimTo(o.getTenantName(), 12), o.getLeaseId(),
                    o.getDueDate(), o.getAmountDue(), o.getDaysLate(), status), isConsole)).append("\n");
            }
            sb.append(borderLine("divider", isConsole)).append("\n");
            sb.append(row("  BREAKDOWN BY DAYS OVERDUE", isConsole)).append("\n");
            sb.append(borderLine("divider", isConsole)).append("\n");
            sb.append(row(String.format("  %-16s  %12s  %14s  %-20s",
                "Days Overdue", "No. Items", "Total Amount", "Action"), isConsole)).append("\n");
            sb.append(borderLine("divider", isConsole)).append("\n");
            sb.append(overdueBandRow("1 - 7 days", 1, 7, "Send reminder", isConsole)).append("\n");
            sb.append(overdueBandRow("8 - 14 days", 8, 14, "Send warning + call", isConsole)).append("\n");
            sb.append(overdueBandRow("15 - 30 days", 15, 30, "Final notice + late fee", isConsole)).append("\n");
            sb.append(overdueBandRow("31+ days", 31, Integer.MAX_VALUE, "Legal action", isConsole)).append("\n");
            sb.append(borderLine("divider", isConsole)).append("\n");
            sb.append(row("  ACTION REQUIRED: Please follow up with tenants listed above.", isConsole)).append("\n");
        }
        sb.append(borderLine("bottom", isConsole)).append("\n\n");
        return sb.toString();
    }

    private String buildRevenueReport(boolean isConsole) {
        StringBuilder sb = new StringBuilder();
        
        String month = revenueReport.getMonth();
        String revId = revenueReport.getReportId();
        double collected = revenueReport.getMonthlyRevenue();
        double outstanding = revenueReport.getTotalOutstanding();
        double gross = revenueReport.getGrossReceivable();
        double collRate = revenueReport.getCollectionRate();
        int onTime = revenueReport.getOnTimePaymentsCount();
        int late = revenueReport.getLatePaymentsCount();
        String revStatus = revenueReport.getStatus();

        sb.append(borderLine("top", isConsole)).append("\n");
        sb.append(row("  MONTHLY REVENUE REPORT", isConsole)).append("\n");
        sb.append(borderLine("mid", isConsole)).append("\n");
        sb.append(row(String.format("  Report ID : %-20s  Generated : %s", revId, generatedOn), isConsole)).append("\n");
        sb.append(row(String.format("  Period    : %-20s  Status    : %s", month, revStatus), isConsole)).append("\n");
        sb.append(borderLine("mid", isConsole)).append("\n");
        sb.append(row("  REVENUE SUMMARY", isConsole)).append("\n");
        sb.append(borderLine("divider", isConsole)).append("\n");
        sb.append(row(String.format("  Total Rent Collected  :  RM %12.2f", collected), isConsole)).append("\n");
        sb.append(row(String.format("  Total Outstanding     :  RM %12.2f", outstanding), isConsole)).append("\n");
        sb.append(row(String.format("  Gross Receivable      :  RM %12.2f", gross), isConsole)).append("\n");
        sb.append(borderLine("divider", isConsole)).append("\n");
        sb.append(row(String.format("  Collection Rate       :  %.2f%%", collRate), isConsole)).append("\n");
        sb.append(borderLine("divider", isConsole)).append("\n");
        sb.append(row("  PAYMENT STATUS", isConsole)).append("\n");
        sb.append(borderLine("divider", isConsole)).append("\n");
        sb.append(row(String.format("  On-Time Payments  :  %d tenant(s)", onTime), isConsole)).append("\n");
        sb.append(row(String.format("  Late / Overdue    :  %d tenant(s)", late), isConsole)).append("\n");
        if (outstanding > 0) {
            sb.append(borderLine("divider", isConsole)).append("\n");
            sb.append(row(String.format("  Status : PRELIMINARY - %d payment(s) still pending/overdue", late), isConsole)).append("\n");
        }
        sb.append(borderLine("bottom", isConsole)).append("\n\n");
        return sb.toString();
    }

    // Unified border generation method
    private static String borderLine(String type, boolean isConsole) {
        String corner1, corner2, line;
        if (isConsole) {
            switch (type) {
                case "top": corner1 = "┌"; corner2 = "┐"; line = "─"; break;
                case "mid": corner1 = "├"; corner2 = "┤"; line = "─"; break;
                case "bottom": corner1 = "└"; corner2 = "┘"; line = "─"; break;
                case "divider": corner1 = "├"; corner2 = "┤"; line = "─"; break;
                default: corner1 = "├"; corner2 = "┤"; line = "─";
            }
        } else {
            corner1 = "+"; corner2 = "+"; line = "-";
        }
        return corner1 + line.repeat(FW) + corner2;
    }

    // Unified row method
    private static String row(String content, boolean isConsole) {
        if (content == null) content = "";
        if (content.length() > TW) content = content.substring(0, TW);
        int padding = TW - content.length();
        String border = isConsole ? "│" : "|";
        return border + " " + content + " ".repeat(padding) + " " + border;
    }

    // Helper methods
    private String overdueBandRow(String range, int from, int to, String action, boolean isConsole) {
        int count = 0;
        double amount = 0;
        for (OverdueTenant o : overdueTenants) {
            if (o.getDaysLate() >= from && o.getDaysLate() <= to) {
                count++;
                amount += o.getAmountDue();
            }
        }
        return row(String.format("  %-16s  %12d  %14.2f  %-20s", range, count, amount, action), isConsole);
    }

    private static String trimTo(String s, int max) {
        if (s == null) return "";
        String t = s.trim();
        if (t.length() <= max) return t;
        return t.substring(0, Math.max(0, max - 1)) + ".";
    }

    private static String trimStr(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + ".";
    }
}