package models;
import java.time.LocalDate;
import java.util.ArrayList;
/* PAH YAN HAN
 */
public class LeaseManager {

    private ArrayList<Lease> leaseList = new ArrayList<>();
    private ArrayList<Payment> paymentList = new ArrayList<>();
    
    public LeaseManager() {
        this.leaseList = new ArrayList<>();
        this.paymentList = new ArrayList<>();
    }

    // ==========================================================
    //  LEASE OPERATIONS
    // ==========================================================
    
    public Lease createLease(Property property, Tenant tenant, Agent agent,
                            LocalDate startDate, LocalDate endDate,
                            double monthlyRent, double depositAmount,
                            double lateFeeAmount, int gracePeriodDays) {
        
        if (property == null || !property.getStatus().equalsIgnoreCase("Available")) {
            System.out.println("[X] Property is not available for lease.");
            return null;
        }
        
        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            System.out.println("[X] Start date must be before end date.");
            return null;
        }
        if (tenant == null || !Double.isFinite(monthlyRent) || monthlyRent <= 0
                || !Double.isFinite(depositAmount) || depositAmount < 0
                || !Double.isFinite(lateFeeAmount) || lateFeeAmount < 0 || gracePeriodDays < 0) {
            System.out.println("[X] Tenant, rent, deposit, late fee or grace period is invalid.");
            return null;
        }
        
        // Get landlord from property
        Landlord landlord = null;
        if (property.getLandlord() != null) {
            landlord = property.getLandlord();
        } else if (property.getLandlordUsername() != null) {
            landlord = new Landlord(property.getLandlordUsername(), "", "", "", "");
        }
        
        Lease lease = new Lease(property, landlord, tenant, agent, startDate, endDate,
                                monthlyRent, depositAmount, lateFeeAmount, gracePeriodDays);
        leaseList.add(lease);
        
        generateAllPayments(lease);
        
        System.out.println("[OK] Lease created successfully: " + lease.getLeaseId());
        return lease;
    }

    public void viewAllLeases() {
        if (leaseList.isEmpty()) {
            System.out.println("\n[!] No lease records found.");
            return;
        }
        
        for (Lease l : leaseList) {
            l.checkAndUpdateStatus();
        }
        
        System.out.println("\n  Total Leases: " + leaseList.size());
        System.out.println("  " + "-".repeat(80));
        System.out.printf("  %-14s %-20s %-20s %-12s %-10s%n",
                          "Agreement #", "Tenant", "Property", "Start Date", "Status");
        System.out.println("  " + "-".repeat(80));
        
        for (Lease l : leaseList) {
            String propName = l.getPropertyName();
            if (propName != null && propName.length() > 18) {
                propName = propName.substring(0, 15) + "...";
            }
            System.out.printf("  %-14s %-20s %-20s %-12s %-10s%n",
                              l.getLeaseId(), 
                              l.getTenantName(), 
                              propName,
                              l.getStartDate(), 
                              l.getStatus());
        }
        System.out.println("  " + "-".repeat(80));
    }

    public Lease findLeaseById(String leaseId) {
        for (Lease l : leaseList) {
            if (l.getLeaseId().equalsIgnoreCase(leaseId)) {
                l.checkAndUpdateStatus();
                return l;
            }
        }
        System.out.println("Lease not found: " + leaseId);
        return null;
    }

    public void terminateLease(String leaseId) {
        Lease l = findLeaseById(leaseId);
        if (l != null) {
            if ("TERMINATED".equals(l.getStatus())) {
                System.out.println("[!] This lease is already terminated.");
                return;
            }
            double outstanding = getBalanceDueNow(leaseId, l.getLateFeeAmount());
        if (outstanding > 0) {
            System.out.println("Warning: There are outstanding payments of RM" + String.format("%.2f", outstanding));
            System.out.println("These will need to be collected separately.");
        }
            l.setStatus("TERMINATED");
            Property prop = l.getProperty();
            boolean hasOtherLease = leaseList.stream().anyMatch(other -> other != l
                    && other.getProperty() == prop && !"TERMINATED".equals(other.getStatus())
                    && !other.getEndDate().isBefore(LocalDate.now()));
            if (prop != null && !hasOtherLease) {
                prop.setStatus("Available");
            }
            System.out.println("[OK] Lease " + leaseId + " has been terminated.");
        }
    }

    // ==========================================================
    // AGENT-SPECIFIC METHODS (View only their own leases)
    // ==========================================================
    
    public ArrayList<Lease> getLeasesByAgent(String agentUsername) {
        ArrayList<Lease> result = new ArrayList<>();
        for (Lease l : leaseList) {
            l.checkAndUpdateStatus();
            if (l.getAgent() != null && 
                l.getAgent().getUsername().equalsIgnoreCase(agentUsername)) {
                result.add(l);
            }
        }
        return result;
    }
    
    public void viewMyLeases(String agentUsername) {
        ArrayList<Lease> myLeases = getLeasesByAgent(agentUsername);
        
        if (myLeases.isEmpty()) {
            System.out.println("\n[!] No lease records found for you.");
            return;
        }
        
        for (Lease l : myLeases) {
            l.checkAndUpdateStatus();
        }
        
        System.out.println("\n  Total Leases Managed: " + myLeases.size());
        System.out.println("  " + "-".repeat(80));
        System.out.printf("  %-14s %-20s %-20s %-12s %-10s%n",
                          "Agreement #", "Tenant", "Property", "Start Date", "Status");
        System.out.println("  " + "-".repeat(80));
        
        for (Lease l : myLeases) {
            String propName = l.getPropertyName();
            if (propName != null && propName.length() > 18) {
                propName = propName.substring(0, 15) + "...";
            }
            System.out.printf("  %-14s %-20s %-20s %-12s %-10s%n",
                              l.getLeaseId(), 
                              l.getTenantName(), 
                              propName,
                              l.getStartDate(), 
                              l.getStatus());
        }
        System.out.println("  " + "-".repeat(80));
    }
    
    public void viewPaymentSummaryForAgent(String agentUsername, String leaseId) {
        ArrayList<Lease> myLeases = getLeasesByAgent(agentUsername);
        Lease targetLease = null;
        
        for (Lease l : myLeases) {
            if (l.getLeaseId().equalsIgnoreCase(leaseId)) {
                targetLease = l;
                break;
            }
        }
        
        if (targetLease == null) {
            System.out.println("[X] You don't have permission to view this lease.");
            return;
        }
        
        viewPaymentSummary(leaseId);
    }
    
    public void viewPaymentHistoryForAgent(String agentUsername, String leaseId) {
        ArrayList<Lease> myLeases = getLeasesByAgent(agentUsername);
        Lease targetLease = null;
        
        for (Lease l : myLeases) {
            if (l.getLeaseId().equalsIgnoreCase(leaseId)) {
                targetLease = l;
                break;
            }
        }
        
        if (targetLease == null) {
            System.out.println("[X] You don't have permission to view this lease.");
            return;
        }
        
        viewPaymentHistory(leaseId);
    }
    
    // ==========================================================
    // LANDLORD-SPECIFIC METHODS (View only leases for their properties)
    // ==========================================================
    
    public ArrayList<Lease> getLeasesByLandlord(String landlordUsername) {
        ArrayList<Lease> result = new ArrayList<>();
        for (Lease l : leaseList) {
            l.checkAndUpdateStatus();
            if (l.getProperty() != null && 
                l.getProperty().getLandlordUsername() != null &&
                l.getProperty().getLandlordUsername().equalsIgnoreCase(landlordUsername)) {
                result.add(l);
            }
        }
        return result;
    }
    
    public void viewMyLeasesAsLandlord(String landlordUsername) {
        ArrayList<Lease> myLeases = getLeasesByLandlord(landlordUsername);
        
        if (myLeases.isEmpty()) {
            System.out.println("\n[!] No lease records found for your properties.");
            return;
        }
        
        System.out.println("\n  Total Leases for Your Properties: " + myLeases.size());
        System.out.println("  " + "-".repeat(80));
        System.out.printf("  %-14s %-20s %-20s %-12s %-10s%n",
                          "Agreement #", "Tenant", "Property", "Start Date", "Status");
        System.out.println("  " + "-".repeat(80));
        
        for (Lease l : myLeases) {
            String propName = l.getPropertyName();
            if (propName != null && propName.length() > 18) {
                propName = propName.substring(0, 15) + "...";
            }
            System.out.printf("  %-14s %-20s %-20s %-12s %-10s%n",
                              l.getLeaseId(), 
                              l.getTenantName() != null ? l.getTenantName() : "N/A",
                              propName,
                              l.getStartDate(), 
                              l.getStatus());
        }
        System.out.println("  " + "-".repeat(80));
    }
    
    public void viewPaymentHistoryForLandlord(String landlordUsername, String leaseId) {
        ArrayList<Lease> myLeases = getLeasesByLandlord(landlordUsername);
        Lease targetLease = null;
        
        for (Lease l : myLeases) {
            if (l.getLeaseId().equalsIgnoreCase(leaseId)) {
                targetLease = l;
                break;
            }
        }
        
        if (targetLease == null) {
            System.out.println("[X] You don't have permission to view this lease.");
            return;
        }
        
        viewPaymentHistory(leaseId);
    }
    
    public void viewPaymentSummaryForLandlord(String landlordUsername, String leaseId) {
        ArrayList<Lease> myLeases = getLeasesByLandlord(landlordUsername);
        Lease targetLease = null;
        
        for (Lease l : myLeases) {
            if (l.getLeaseId().equalsIgnoreCase(leaseId)) {
                targetLease = l;
                break;
            }
        }
        
        if (targetLease == null) {
            System.out.println("[X] You don't have permission to view this lease.");
            return;
        }
        
        viewPaymentSummary(leaseId);
    }
    
    
    // ==========================================================
    // TENANT-SPECIFIC METHODS
    // ==========================================================
    
    public ArrayList<Lease> getActiveLeasesByTenant(String tenantUsername) {
        ArrayList<Lease> result = new ArrayList<>();
        for (Lease l : leaseList) {
            l.checkAndUpdateStatus();
            if (l.getTenantUsername() != null && 
                l.getTenantUsername().equalsIgnoreCase(tenantUsername) &&
                l.getStatus().equals("ACTIVE")) {
                result.add(l);
            }
        }
        return result;
    }
    
    public ArrayList<Lease> getAllLeasesByTenant(String tenantUsername) {
        ArrayList<Lease> result = new ArrayList<>();
        for (Lease l : leaseList) {
            l.checkAndUpdateStatus();
            if (l.getTenantUsername() != null && 
                l.getTenantUsername().equalsIgnoreCase(tenantUsername)) {
                result.add(l);
            }
        }
        return result;
    }
    
    public void viewMyLeasesAsTenant(String tenantUsername) {
        ArrayList<Lease> myLeases = getAllLeasesByTenant(tenantUsername);
        
        if (myLeases.isEmpty()) {
            System.out.println("\n[!] You have no lease records.");
            return;
        }
        
        System.out.println("\n  Total Leases: " + myLeases.size());
        System.out.println("  " + "-".repeat(80));
        System.out.printf("  %-14s %-20s %-20s %-12s %-10s%n",
                          "Agreement #", "Property", "Agent", "Start Date", "Status");
        System.out.println("  " + "-".repeat(80));
        
        for (Lease l : myLeases) {
            String propName = l.getPropertyName();
            if (propName != null && propName.length() > 18) {
                propName = propName.substring(0, 15) + "...";
            }
            System.out.printf("  %-14s %-20s %-20s %-12s %-10s%n",
                              l.getLeaseId(), 
                              propName,
                              l.getAgentName() != null ? l.getAgentName() : "N/A",
                              l.getStartDate(), 
                              l.getStatus());
        }
        System.out.println("  " + "-".repeat(80));
    }
    
    public void viewLeaseDetailsForTenant(String tenantUsername, String leaseId) {
        ArrayList<Lease> myLeases = getAllLeasesByTenant(tenantUsername);
        Lease targetLease = null;
 
        for (Lease l : myLeases) {
            if (l.getLeaseId().equalsIgnoreCase(leaseId)) {
                targetLease = l;
                break;
            }
        }
 
        if (targetLease == null) {
            System.out.println("[X] You don't have permission to view this lease.");
            return;
        }
 
        targetLease.checkAndUpdateStatus();
        System.out.println(targetLease.toString());
    }
 
    public void viewPaymentHistoryForTenant(String tenantUsername, String leaseId) {
        ArrayList<Lease> myLeases = getAllLeasesByTenant(tenantUsername);
        Lease targetLease = null;
        
        for (Lease l : myLeases) {
            if (l.getLeaseId().equalsIgnoreCase(leaseId)) {
                targetLease = l;
                break;
            }
        }
        
        if (targetLease == null) {
            System.out.println("[X] You don't have permission to view this lease.");
            return;
        }
        
        viewPaymentHistory(leaseId);
    }
    
    public void viewPaymentSummaryForTenant(String tenantUsername, String leaseId) {
        ArrayList<Lease> myLeases = getAllLeasesByTenant(tenantUsername);
        Lease targetLease = null;
        
        for (Lease l : myLeases) {
            if (l.getLeaseId().equalsIgnoreCase(leaseId)) {
                targetLease = l;
                break;
            }
        }
        
        if (targetLease == null) {
            System.out.println("[X] You don't have permission to view this lease.");
            return;
        }
        
        viewPaymentSummary(leaseId);
    }
    
    public int countActiveLeasesByTenant(String tenantUsername) {
        return getActiveLeasesByTenant(tenantUsername).size();
    }

    // ==========================================================
    // PAYMENT OPERATIONS
    // ==========================================================

    private void generateAllPayments(Lease lease) {
        if (lease == null) return;

        LocalDate due = lease.getStartDate();
        int monthCount = 1;
        
        while (!due.isAfter(lease.getEndDate())) {
            int month = due.getMonthValue();
            int year = due.getYear();
            
            Payment p = new Payment(lease, lease.getTenant(), month, year, 
                                    lease.getMonthlyRent(), due);
            
            paymentList.add(p);
            
            monthCount++;
            due = lease.getStartDate().plusMonths(monthCount - 1);
        }
        System.out.println("[OK] " + (monthCount - 1) + " payment records generated for " + lease.getLeaseId());
    }

    public void makePayment(String paymentId, String tenantUsername) {
        Payment p = findPaymentById(paymentId);
        if (p == null) return;
        
        if (p.getTenant() == null || !p.getTenant().getUsername().equalsIgnoreCase(tenantUsername)) {
            System.out.println("[X] You don't have permission to make this payment.");
            return;
        }

        if (p.getStatus().equals("PAID")) {
            System.out.println("[!] This payment is already paid.");
            return;
        }
        
        p.applyLateFee(p.getLease() != null ? p.getLease().getLateFeeAmount() : 0);
        p.markAsPaid();
        System.out.println("\n[OK] Payment successful!");
        System.out.println("     Payment ID : " + p.getPaymentId());
        System.out.println("     Month      : " + p.getMonth());
        System.out.println("     Amount Paid: RM" + String.format("%.2f", p.getTotalAmountDue()));
        System.out.println("     Paid On    : " + p.getPaymentDate());
    }

    public void viewPaymentHistory(String leaseId) {
        Lease lease = findLeaseById(leaseId);
        if (lease == null) return;

        System.out.println("\n+--------------------------------------------------------------------------+");
        System.out.println("|                           PAYMENT HISTORY                                |");
        System.out.println("+------------------+--------------+------------+------------+--------------+");
        System.out.printf("|  %-15s | %-12s | %-10s | %-10s | %-12s |\n",
                           "Month", "Due Date", "Amount", "Status", "Late Fee");
        System.out.println("+------------------+--------------+------------+------------+--------------+");

        double totalPaid = 0;
        boolean found = false;
        int lastYear = -1;

        for (Payment p : paymentList) {
            if (p.getLeaseId() != null && p.getLeaseId().equalsIgnoreCase(leaseId)) {
                found = true;

                int currentYear = p.getPaymentYear();
                if (lastYear != -1 && currentYear != lastYear) {
                    System.out.println("+------------------+--------------+------------+------------+--------------+");
                    System.out.printf("| >>> YEAR: %61d  |\n", currentYear);
                    System.out.println("+------------------+--------------+------------+------------+--------------+");
                }
                lastYear = currentYear;

                p.applyLateFee(lease.getLateFeeAmount());
                String feeStr = p.getLateFee() > 0 ? "RM" + String.format("%.2f", p.getLateFee()) : "-";

                System.out.printf("|  %-15s | %-12s | RM%-8.2f | %-10s | %-12s |\n",
                    p.getMonth(), p.getDueDate(), p.getAmount(), p.getStatusLabel(), feeStr);
                
                if (p.getStatus().equals("PAID")) {
                    totalPaid += p.getTotalAmountDue();
                }
            }
        }

        System.out.println("+------------------+--------------+------------+------------+--------------+");

        if (!found) {
            System.out.println("|  No payment records found for this lease.                               |");
            System.out.println("+-----------------+--------------+------------+------------+--------------+");
            return;
        }

        double dueNow = getBalanceDueNow(leaseId, lease.getLateFeeAmount());
        double future = getFutureBalance(leaseId);
        LocalDate nextDate = getNextUnpaidDate(leaseId);

        System.out.println("\n  Total Paid To Date : RM" + String.format("%.2f", totalPaid));
        System.out.println("  Balance Due (Now)  : RM" + String.format("%.2f", dueNow));
        System.out.println("  Future Balance     : RM" + String.format("%.2f", future));
        System.out.println("  Next Payment       : RM" + String.format("%.2f", lease.getMonthlyRent())
                           + "  |  Due: " + (nextDate != null ? nextDate : "N/A"));
    }

    public void viewPaymentSummary(String leaseId) {
        Lease lease = findLeaseById(leaseId);
        if (lease == null) return;

        double totalPaid = getTotalPaid(leaseId);
        double dueNow = getBalanceDueNow(leaseId, lease.getLateFeeAmount());
        double futureBal = getFutureBalance(leaseId);
        LocalDate nextDue = getNextUnpaidDate(leaseId);

        String payStatus = dueNow > 0 ? "[PAYMENT DUE]" : "[UP TO DATE]";

        System.out.println("+------------------------------------------------------------------------------+");
        System.out.println("|                            PAYMENT SUMMARY                                   |");
        System.out.println("+------------------------------------------------------------------------------+");
        System.out.printf("| Total Paid    : RM%-12.2f       Amount Due Now : RM%-12.2f          |\n",
                           totalPaid, dueNow);
        System.out.printf("| Future Balance: RM%-12.2f      Payment Status : %-20s    |\n",
                           futureBal, payStatus);
        System.out.printf("| Next Payment  : RM%-12.2f      Due Date       : %-15s         |\n",
                           lease.getMonthlyRent(), nextDue != null ? nextDue : "Lease Ended");
        System.out.println("+------------------------------------------------------------------------------+");
    }

    public void viewAllPayments() {
        if (paymentList.isEmpty()) {
            System.out.println("\n[!] No payment records found.");
            return;
        }
        
        System.out.println("\n+-------------+----------------------+------------+------------+--------------+");
        System.out.println("|                         ALL PAYMENTS RECORDS                                |");
        System.out.println("+-------------+----------------------+------------+------------+--------------+");
        System.out.printf("| %-10s | %-20s | %-10s | %-12s | %-12s |\n",
                          "Payment ID", "Tenant", "Month", "Amount", "Status");
        System.out.println("+-------------+----------------------+------------+------------+--------------+");

        for (Payment p : paymentList) {
            System.out.printf("| %-10s | %-20s | %-10s | RM%-8.2f | %-12s |\n",
                              p.getPaymentId(),
                              p.getTenantName() != null && p.getTenantName().length() > 18 ? 
                                  p.getTenantName().substring(0, 16) : p.getTenantName(),
                              p.getMonth().substring(0, Math.min(10, p.getMonth().length())),
                              p.getAmount(),
                              p.getStatusLabel());
        }
        System.out.println("+-------------+----------------------+------------+------------+--------------+");
    }

    

    public void viewPendingPayments(String leaseId) {
        Lease lease = findLeaseById(leaseId);
        if (lease == null) return;
        
        System.out.println("\n  Pending / Overdue Payments for Lease: " + leaseId);
        System.out.println("  " + "-".repeat(50));
        boolean found = false;
        
        for (Payment p : paymentList) {
            if (p.getLeaseId() != null && p.getLeaseId().equalsIgnoreCase(leaseId) && !p.getStatus().equals("PAID")) {
                p.applyLateFee(lease.getLateFeeAmount());
                System.out.println("  Payment ID : " + p.getPaymentId());
                System.out.println("  Month      : " + p.getMonth());
                System.out.println("  Due Date   : " + p.getDueDate());
                System.out.println("  Amount     : RM" + String.format("%.2f", p.getTotalAmountDue()));
                System.out.println("  Status     : " + p.getStatusLabel());
                System.out.println("  " + "-".repeat(50));
                found = true;
            }
        }
        
        if (!found) {
            System.out.println("  [OK] No pending payments.");
        }
    }

    public Payment findPaymentById(String paymentId) {
        for (Payment p : paymentList) {
            if (p.getPaymentId().equalsIgnoreCase(paymentId)) {
                return p;
            }
        }
        System.out.println("[X] Payment not found: " + paymentId);
        return null;
    }

    // ==========================================================
    // HELPER METHODS
    // ==========================================================

    private LocalDate getNextUnpaidDate(String leaseId) {
        return paymentList.stream()
            .filter(p -> leaseId.equalsIgnoreCase(p.getLeaseId()) && !"PAID".equals(p.getStatus()))
            .map(Payment::getDueDate).min(LocalDate::compareTo).orElse(null);
    }

    private double getTotalPaid(String leaseId) {
        double total = 0;
        for (Payment p : paymentList) {
            if (p.getLeaseId() != null && p.getLeaseId().equalsIgnoreCase(leaseId) && p.getStatus().equals("PAID")) {
                total += p.getTotalAmountDue();
            }
        }
        return total;
    }

    private double getBalanceDueNow(String leaseId, double lateFee) {
        double total = 0;
        LocalDate today = LocalDate.now();
        for (Payment p : paymentList) {
            if (p.getLeaseId() != null && p.getLeaseId().equalsIgnoreCase(leaseId) && !p.getStatus().equals("PAID")) {
                if (!p.getDueDate().isAfter(today)) {
                    p.applyLateFee(lateFee);
                    total += p.getTotalAmountDue();
                }
            }
        }
        return total;
    }

    private double getFutureBalance(String leaseId) {
        double total = 0;
        LocalDate today = LocalDate.now();
        for (Payment p : paymentList) {
            if (p.getLeaseId() != null && p.getLeaseId().equalsIgnoreCase(leaseId) && !p.getStatus().equals("PAID")) {
                if (p.getDueDate().isAfter(today)) {
                    total += p.getAmount();
                }
            }
        }
        return total;
    }

    public int getLeaseCount() {
        return leaseList.size();
    }

    public ArrayList<Lease> getAllLeases() {
        return leaseList;
    }

    public Payment[] getAllPayments() {
        return paymentList.toArray(new Payment[0]);
    }

    public ArrayList<Payment> getPaymentList() {
        return paymentList;
    }

}
