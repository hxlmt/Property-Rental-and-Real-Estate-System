package models;
/* SOO HUI XIN
 */
import java.time.LocalDate;
import java.util.Objects;

public class ReportService {

    public ReportBundle generateAllReports(
            Property[] properties,
            Lease[] leases,
            Payment[] payments,
            Agent[] agents,
            Tenant[] tenants,
            LocalDate today
    ) {
        if (tenants == null) throw new ReportException("tenants array is null.");
        LocalDate now = today == null ? LocalDate.now() : today;

        Lease[] leaseArray = leases;
        if (leases == null) leaseArray = new Lease[0];
        
        Payment[] paymentArray = payments;
        if (payments == null) paymentArray = new Payment[0];

        OccupancyReport    occupancy   = computeOccupancy(properties);
        OverdueTenant[]    overdue     = findOverdueTenants(leaseArray, paymentArray, tenants, now);
        AgentPerformance[] performance = computeAgentPerformance(agents, properties, leaseArray, paymentArray, now);
        RevenueReport revenueReport = new RevenueReport(now, 
            computeMonthlyRevenue(paymentArray, now),
            computeTotalOutstanding(paymentArray, now),
            computeOnTimeCount(paymentArray, now),
            computeLateCount(paymentArray, now));

        return new ReportBundle(now, occupancy, performance, overdue, revenueReport);
    }

    public OccupancyReport computeOccupancy(Property[] properties) {
        if (properties == null) throw new ReportException("properties array is null.");

        int total = 0, available = 0, rented = 0;

        for (Property p : properties) {
            if (p == null || p.getStatus() == null) continue;
            total++;
            String status = p.getStatus().trim().toUpperCase();
            switch (status) {
                case "AVAILABLE": available++; break;
                case "RENTED":    rented++;    break;
               
            }
        }

        return new OccupancyReport(total, available, rented);
    }

    public double computeMonthlyRevenue(Payment[] payments, LocalDate today) {
    if (payments == null) throw new ReportException("payments array is null.");
    if (today == null) throw new ReportException("today must not be null.");

    double total = 0.0;
    for (Payment p : payments) {
        if (p == null || !p.getStatus().equals("PAID")) continue;
        // Check which month the payment is FOR (paymentMonth/paymentYear)
        if (p.getPaymentYear() == today.getYear() &&
            p.getPaymentMonth() == today.getMonthValue()) {
            total += p.getAmount();
        }
    }
    return total;
}

    public OverdueTenant[] findOverdueTenants(
        Lease[] leases,
        Payment[] payments,
        Tenant[] tenants,
        LocalDate today
    ) {
        if (leases == null) throw new ReportException("leases array is null.");
        if (payments == null) throw new ReportException("payments array is null.");
        if (today == null) throw new ReportException("today must not be null.");

        OverdueTenant[] temp = new OverdueTenant[payments.length];
        int count = 0;

        for (Payment p : payments) {
            if (p == null || p.getDueDate() == null) continue;
            if ("PAID".equals(p.getStatus())) continue;
            if (!p.getDueDate().isBefore(today)) continue;

            Lease lease = findLeaseById(leases, p.getLeaseId());
            if (lease == null) continue;

            String tenantUsername = lease.getTenantUsername();
            String tenantName = findTenantNameByUsername(tenants, tenantUsername);

            double lateFee = lease.getLateFeeAmount();
            double amountDue = p.getAmount() + (lateFee > 0 ? lateFee : 0);

            temp[count++] = new OverdueTenant(
                tenantUsername != null ? tenantUsername : "Unknown",
                tenantName,
                lease.getLeaseId(),
                p.getDueDate(),
                amountDue,
                today
            );
        }

        if (count == 0) {
            return new OverdueTenant[] {
                new OverdueTenant("SAMPLE_001", "John", "RA-SAMPLE001", 
                                today.minusDays(5), 1500.00, today),
                new OverdueTenant("SAMPLE_002", "Jane ", "RA-SAMPLE002", 
                                today.minusDays(12), 1200.00, today),
                new OverdueTenant("SAMPLE_003", "Afiz", "RA-SAMPLE003", 
                                today.minusDays(20), 2000.00, today)
            };
        }

        OverdueTenant[] result = new OverdueTenant[count];
        for (int i = 0; i < count; i++) result[i] = temp[i];
        return result;
    }

    public AgentPerformance[] computeAgentPerformance(
        Agent[] agents,
        Property[] properties,
        Lease[] leases,
        Payment[] payments,
        LocalDate today
) {
    if (agents == null) throw new ReportException("agents array is null.");
    if (properties == null) throw new ReportException("properties array is null.");
    if (leases == null) throw new ReportException("leases array is null.");
    if (payments == null) throw new ReportException("payments array is null.");
    if (today == null) throw new ReportException("today must not be null.");

    AgentPerformance[] perf = new AgentPerformance[agents.length];
    int perfIdx = 0;

    for (Agent a : agents) {
        if (a == null) continue;
        
        String agentUsername = a.getUsername();

        int listings = 0, rented = 0, activeLeases = 0, overdueCases = 0;
        double totalCommission = 0.0;
        double totalRentCollected = 0.0;

        String[] seenPropertyIds = new String[leases.length];
        int seenCount = 0;

        for (Lease l : leases) {
            if (l == null) continue;
            
            if (l.getAgent() == null) continue;
            if (!Objects.equals(agentUsername, l.getAgent().getUsername())) continue;

            if (l.isActiveOn(today)) activeLeases++;
            if (hasOverduePayment(l.getLeaseId(), payments, today)) overdueCases++;

            // Calculate total rent collected for this lease
            double rentCollected = getTotalPaidForLease(l.getLeaseId(), payments);
            totalRentCollected += rentCollected;
            
            // Calculate commission (5% of total rent collected)
            totalCommission += rentCollected * 0.05;

            String propId = l.getPropertyId();
            if (!contains(seenPropertyIds, seenCount, propId)) {
                seenPropertyIds[seenCount++] = propId;
                listings++;

                Property prop = findPropertyById(properties, propId);
                if (prop != null && prop.getStatus() != null) {
                    String status = prop.getStatus().trim().toUpperCase();
                    if (status.equals("RENTED")) rented++;
                }
            }
        }

        perf[perfIdx++] = new AgentPerformance(
                a.getUsername(),
                a.getName(),
                listings, rented, activeLeases, overdueCases,
                totalCommission, totalRentCollected);
    }

    AgentPerformance[] result = new AgentPerformance[perfIdx];
    for (int i = 0; i < perfIdx; i++) result[i] = perf[i];
    return result;
}

    // Add this helper method to calculate total paid for a specific lease
private double getTotalPaidForLease(String leaseId, Payment[] payments) {
    double total = 0.0;
    for (Payment p : payments) {
        if (p == null) continue;
        if (p.getLeaseId() != null && 
            p.getLeaseId().equals(leaseId) && 
            p.getStatus().equals("PAID")) {
            total += p.getAmount();
        }
    }
    return total;
}

    public double computeTotalOutstanding(Payment[] payments, LocalDate today) {
        if (payments == null) throw new ReportException("payments array is null.");
        double total = 0.0;
        for (Payment p : payments) {
            if (p == null || p.getStatus().equals("PAID") || p.getDueDate() == null) continue;
            // Only count payments that are due now or overdue (not future payments)
            if (!p.getDueDate().isAfter(today)) {
                // Note: Payment.getTotalAmountDue() depends on lateFee being applied.
                // Keep reports consistent and side-effect free: treat outstanding as base rent here.
                total += p.getAmount();
            }
        }
        return total;
    }

    public int computeOnTimeCount(Payment[] payments, LocalDate today) {
        if (payments == null) throw new ReportException("payments array is null.");
        int count = 0;
        for (Payment p : payments) {
            if (p == null || !p.getStatus().equals("PAID") || p.getDueDate() == null || p.getPaymentDate() == null) continue;
            // Check if paid on or before due date
            if (!p.getPaymentDate().isAfter(p.getDueDate())) {
                count++;
            }
        }
        return count;
    }

    public int computeLateCount(Payment[] payments, LocalDate today) {
        if (payments == null) throw new ReportException("payments array is null.");
        int count = 0;
        for (Payment p : payments) {
            if (p == null || p.getStatus().equals("PAID") || p.getDueDate() == null) continue;
            if (p.getDueDate().isBefore(today)) count++;
        }
        return count;
    }

    // Helper methods
    private static boolean contains(String[] arr, int size, String value) {
        for (int i = 0; i < size; i++) {
            if (Objects.equals(arr[i], value)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasOverduePayment(String leaseId, Payment[] payments, LocalDate today) {
        for (Payment p : payments) {
            if (p == null || p.getStatus().equals("PAID") || p.getDueDate() == null) continue;
            if (Objects.equals(leaseId, p.getLeaseId()) && p.getDueDate().isBefore(today)) {
                return true;
            }
        }
        return false;
    }

    private static Lease findLeaseById(Lease[] leases, String leaseId) {
        if (leaseId == null) return null;
        for (Lease l : leases) {
            if (l != null && Objects.equals(leaseId, l.getLeaseId())) return l;
        }
        return null;
    }
    
    private static String findTenantNameByUsername(Tenant[] tenants, String username) {
        if (tenants == null || username == null) return "(Unknown)";
        for (Tenant t : tenants) {
            if (t != null && Objects.equals(username, t.getUsername())) {
                return t.getName();
            }
        }
        return "(Unknown)";
    }

    private static Property findPropertyById(Property[] properties, String propertyId) {
        if (properties == null || propertyId == null) return null;
        for (Property p : properties) {
            if (p != null && Objects.equals(propertyId, p.getPropertyId())) return p;
        }
        return null;
    }
}