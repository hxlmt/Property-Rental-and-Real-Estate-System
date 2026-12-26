package models;

import java.time.LocalDate;
import java.util.Scanner;
import java.nio.file.Files;
import java.nio.file.Path;

/** Runs real application/model methods with synthetic users and console input. */
public class WorkflowTests {
    static int passed, failed;
    static Tenant tenant = new Tenant("testtenant", "123", "Test Tenant", "t@example.com", "012");
    static Agent agent = new Agent("testagent", "123", "Test Agent", "a@example.com", "013");
    static Property property() {
        return new Residential("Test home", "Test", 2, 1, "KL", 1000, 800, "Condo", "john");
    }
    static Lease lease(LeaseManager manager, Property p, LocalDate start, LocalDate end) {
        return manager.createLease(p, tenant, agent, start, end, 1000, 2000, 50, 3);
    }
    static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
    static void eq(double actual, double expected) {
        check(Math.abs(actual - expected) < 0.001, "expected " + expected + ", got " + actual);
    }
    interface Task { void run() throws Exception; }
    static void test(String name, Task task) {
        try { task.run(); passed++; System.out.println("PASS: " + name); }
        catch (Throwable ex) { failed++; System.out.println("FAIL: " + name + " - " + ex); }
    }
    public static void main(String[] args) throws Exception {
        LocalDate today = LocalDate.now();
        test("registration, duplicate prevention and isolated user stores", () -> {
            UserService one = new UserService(), two = new UserService();
            check(one.register(tenant), "register");
            check(!one.register(tenant), "duplicate accepted");
            check(one.login("testtenant", "123") == tenant, "login");
            check(two.login("testtenant", "123") == null, "stores leaked");
        });
        test("rental submission and approval update application, property and lease", () -> {
            PropertyManagement pm = new PropertyManagement(); pm.loadSampleProperties();
            SearchApplicationModule app = new SearchApplicationModule(pm);
            LeaseManager manager = new LeaseManager(); app.setLeaseManager(manager);
            String id = pm.getAllProperties()[0].getPropertyId();
            app.setCurrentUser(tenant);
            app.setScanner(new Scanner(id + "\n01/01/2027\n12\nTest application\n\n"));
            app.submitRentalApplication();
            Application submitted = app.getApplications()[0];
            check("Pending".equals(submitted.getStatus()), "initial status");
            app.setCurrentUser(agent);
            app.setScanner(new Scanner(submitted.getApplicationID() + "\n1\n2027-01-01\n2027-12-31\n2000\n50\n3\n\n"));
            app.approveRejectApplication();
            check(manager.getLeaseCount() == 1, "lease missing");
            check("Rented".equals(submitted.getProperty().getStatus()), "property not rented");
            check("Approved".equals(submitted.getStatus()), "approved rental still pending");
            check(manager.getAllPayments().length == 12, "expected 12 monthly payments");
        });
        test("terminated lease remains terminated on lookup and reports", () -> {
            LeaseManager m = new LeaseManager(); Property p = property();
            Lease l = lease(m, p, today, today.plusMonths(1).minusDays(1));
            m.terminateLease(l.getLeaseId());
            check("TERMINATED".equals(m.findLeaseById(l.getLeaseId()).getStatus()), "termination reversed");
            check(!l.isActiveOn(today), "terminated counted active");
            check("Available".equals(p.getStatus()), "property not released");
        });
        test("repeated termination cannot release a newer tenant's property", () -> {
            LeaseManager m = new LeaseManager(); Property p = property();
            Lease old = lease(m, p, today, today.plusMonths(1));
            m.terminateLease(old.getLeaseId());
            check(lease(m, p, today, today.plusMonths(1)) != null, "new lease");
            m.terminateLease(old.getLeaseId());
            check("Rented".equals(p.getStatus()), "active property released by old termination");
        });
        test("month-end due dates retain the original billing day", () -> {
            LeaseManager m = new LeaseManager();
            Lease l = lease(m, property(), LocalDate.of(2027,1,31), LocalDate.of(2027,4,29));
            check(m.getAllPayments()[2].getDueDate().equals(LocalDate.of(2027,3,31)), "March due date drifted");
            check(l.getLeaseDurationMonths() == m.getAllPayments().length, "duration/payment count differ");
        });
        test("late fees respect the agreed grace period", () -> {
            LeaseManager m = new LeaseManager();
            lease(m, property(), today.minusDays(1), today.plusMonths(1).minusDays(2));
            Payment p = m.getAllPayments()[0]; p.applyLateFee(50);
            eq(p.getLateFee(), 0);
        });
        test("late payment retains fee and cannot be paid twice", () -> {
            LeaseManager m = new LeaseManager();
            lease(m, property(), today.minusDays(10), today.plusMonths(1).minusDays(11));
            Payment p = m.getAllPayments()[0];
            m.makePayment(p.getPaymentId(), tenant.getUsername());
            check("PAID".equals(p.getStatus()), "not paid"); eq(p.getTotalAmountDue(), 1050);
            LocalDate paidOn = p.getPaymentDate();
            m.makePayment(p.getPaymentId(), tenant.getUsername());
            check(paidOn.equals(p.getPaymentDate()), "duplicate changed receipt");
        });
        test("payment ownership prevents another tenant paying", () -> {
            LeaseManager m = new LeaseManager(); lease(m, property(), today, today.plusMonths(1));
            Payment p = m.getAllPayments()[0]; m.makePayment(p.getPaymentId(), "other");
            check(!"PAID".equals(p.getStatus()), "unauthorized payment");
        });
        test("no arrears means an empty overdue report", () -> {
            check(new ReportService().findOverdueTenants(new Lease[0], new Payment[0], new Tenant[0], today).length == 0,
                "fabricated arrears");
        });
        test("reports and payment totals agree on grace period and late fee", () -> {
            LeaseManager m = new LeaseManager();
            Lease l = lease(m, property(), today.minusDays(10), today.plusDays(10));
            ReportService r = new ReportService();
            eq(r.computeTotalOutstanding(m.getAllPayments(), today), 1050);
            check(r.findOverdueTenants(new Lease[]{l}, m.getAllPayments(), new Tenant[]{tenant}, today).length == 1, "missing overdue");
        });
        test("rented property cannot receive a second lease", () -> {
            LeaseManager m = new LeaseManager(); Property p = property();
            lease(m, p, today, today.plusMonths(1));
            check(lease(m,p,today,today.plusMonths(1)) == null, "double lease");
        });
        test("invalid lease amounts and dates are rejected without side effects", () -> {
            for (double amount : new double[]{-1, Double.NaN, Double.POSITIVE_INFINITY}) {
                LeaseManager m = new LeaseManager(); Property p = property();
                check(m.createLease(p, tenant, agent, today, today.plusMonths(1), 1000, amount, 50, 3) == null, "invalid deposit accepted");
                check(m.getLeaseCount() == 0 && "Available".equals(p.getStatus()), "failed creation mutated state");
            }
        });
        test("independent property stores start empty", () -> {
            PropertyManagement one = new PropertyManagement(); one.loadSampleProperties();
            PropertyManagement two = new PropertyManagement();
            check(two.getPropertyCount() == 0, "property count leaked");
        });
        test("reports export to a real UTF-8 text file", () -> {
            LeaseManager m = new LeaseManager(); Property p = property();
            Lease l = lease(m,p,today,today.plusMonths(1).minusDays(1));
            m.makePayment(m.getAllPayments()[0].getPaymentId(), tenant.getUsername());
            ReportBundle b = new ReportService().generateAllReports(new Property[]{p}, new Lease[]{l}, m.getAllPayments(), new Agent[]{agent}, new Tenant[]{tenant}, today);
            eq(b.getRevenueReport().getMonthlyRevenue(), 1000);
            check(b.getOccupancy().getRentedCount() == 1, "occupancy");
            Path output = Files.createTempFile("property-report-", ".txt");
            try { new ReportExporter().exportToFile(output.toString(), b); check(Files.size(output) > 100, "empty export"); }
            finally { Files.deleteIfExists(output); }
        });
        test("property add, edit, delete and report counts", () -> {
            PropertyManagement pm = new PropertyManagement();
            pm.setCurrentUser(new Landlord("john", "123", "John", "j@example.com", "012"));
            pm.setScanner(new Scanner("1\nNew home\nTest description\n2\n1\nKL\n1000\n800\nCondo\n\n"));
            pm.addProperty(); check(pm.getPropertyCount() == 1, "add failed");
            String id = pm.getAllProperties()[0].getPropertyId();
            pm.setScanner(new Scanner(id + "\n1\nRenamed home\n\n")); pm.editProperty();
            check("Renamed home".equals(pm.getAllProperties()[0].getTitle()), "edit failed");
            pm.setScanner(new Scanner(id + "\n\n")); pm.deleteProperty();
            check(pm.getPropertyCount() == 0, "delete failed");
            check(new ReportService().computeOccupancy(pm.getAllProperties()).getTotalProperties() == 0, "deleted property remains in report");
        });
        test("viewing date validation, update and cancellation", () -> {
            PropertyManagement pm = new PropertyManagement(); pm.loadSampleProperties();
            SearchApplicationModule app = new SearchApplicationModule(pm); app.setCurrentUser(tenant);
            app.setScanner(new Scanner(pm.getAllProperties()[0].getPropertyId() + "\n29/02/2027\n28/02/2027\n10:00 AM\nTest\n\n"));
            app.submitViewingRequest(); ViewingRequest v = (ViewingRequest)app.getApplications()[0];
            check("28/02/2027".equals(v.getPreferredDate()), "non-leap February accepted");
            app.setScanner(new Scanner(v.getApplicationID() + "\n01/03/2027\n11:00 AM\nUpdated\n\n"));
            app.updateApplication(); check("Updated".equals(v.getAddNote()), "update failed");
            app.setScanner(new Scanner(v.getApplicationID() + "\nY\n\n")); app.cancelApplication();
            check("Cancelled".equals(v.getStatus()), "cancel failed");
        });
        test("rejected rental leaves property available without payments", () -> {
            PropertyManagement pm = new PropertyManagement(); pm.loadSampleProperties();
            SearchApplicationModule app = new SearchApplicationModule(pm); LeaseManager m = new LeaseManager();
            app.setLeaseManager(m); app.setCurrentUser(tenant);
            app.setScanner(new Scanner(pm.getAllProperties()[0].getPropertyId() + "\n01/01/2027\n1\nTest\n\n"));
            app.submitRentalApplication(); Application a = app.getApplications()[0];
            app.setCurrentUser(agent); app.setScanner(new Scanner(a.getApplicationID() + "\n2\n\n"));
            app.approveRejectApplication();
            check("Rejected".equals(a.getStatus()) && "Available".equals(a.getProperty().getStatus()), "rejection state");
            check(m.getAllPayments().length == 0, "rejected request created payments");
        });
        test("invalid grace, rent, null tenant and reversed dates are rejected", () -> {
            LeaseManager m = new LeaseManager(); Property p = property();
            check(m.createLease(p,tenant,agent,today,today.plusDays(2),0,0,0,0) == null, "zero rent");
            check(m.createLease(p,tenant,agent,today,today.plusDays(2),1000,0,-1,0) == null, "negative fee");
            check(m.createLease(p,tenant,agent,today,today.plusDays(2),1000,0,0,-1) == null, "negative grace");
            check(m.createLease(p,null,agent,today,today.plusDays(2),1000,0,0,0) == null, "null tenant");
            check(m.createLease(p,tenant,agent,null,today,1000,0,0,0) == null, "null date");
            check(lease(m,p,today,today.minusDays(1)) == null, "reversed dates");
            check(m.getLeaseCount() == 0, "invalid lease stored");
        });
        test("report does not charge a fee during grace period", () -> {
            LeaseManager m = new LeaseManager();
            Lease l = lease(m,property(),today.minusDays(1),today.plusDays(10));
            ReportService r = new ReportService(); eq(r.computeTotalOutstanding(m.getAllPayments(),today),1000);
            check(r.findOverdueTenants(new Lease[]{l},m.getAllPayments(),new Tenant[]{tenant},today).length == 0, "grace reported late");
        });
        System.out.println("RESULT: " + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
