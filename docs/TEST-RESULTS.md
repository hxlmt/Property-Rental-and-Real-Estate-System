# Test Results

## Tested source and environment

- Repository: `hxlmt/Property-Rental-and-Real-Estate-System`.
- Starting commit: `552944e` (Initial commit), followed by the fixes in this package.
- Environment: Windows x64, Java/JDK 21.0.12.1.
- Test data: synthetic users and application input plus the project's built-in demo accounts. No real payments or personal accounts were used.

## Results

- **19 workflow/regression scenarios passed.** The initial 14-scenario baseline reproduced 10 failures before the fixes.
- **One main-menu end-to-end scenario passed**, including 10 output checkpoints and reading back an actual exported report.
- Tests invoke the real Java models and application methods. The main-menu test launches `models.Main` as a separate process and supplies console input. It does not replace business logic.
- Calendar Sync was tested separately; its files are not included in this package.

### Workflow/regression coverage

1. Registration, duplicate registration and independent user stores.
2. Rental submission and approval create a lease, mark the property rented, update the application to Approved and generate monthly bills.
3. Termination survives subsequent lookups and active-lease checks.
4. Repeating termination cannot release a property occupied under a newer lease.
5. Month-end bill dates keep the original day; duration matches generated bill count.
6. No late fee inside the grace period.
7. Late payment preserves its fee; duplicate payment leaves its receipt unchanged.
8. A different tenant cannot pay another tenant's bill.
9. No unpaid late bills produces an empty overdue report, without fabricated sample rows.
10. Outstanding and overdue calculations include the applicable fee consistently.
11. A rented property cannot receive a second lease.
12. Negative, NaN and infinite deposits are rejected without mutation.
13. Independent property stores start empty.
14. Report generation, occupancy, paid rent and real UTF-8 file export.
15. Add, edit and delete a property; deleted entries do not remain in reports.
16. Viewing-request date validation, edit and cancellation, including rejecting 29 February in a non-leap year.
17. Rejecting a rental leaves the property available and generates no bills.
18. Invalid rent, fee, grace, tenant and date inputs are rejected.
19. Outstanding rent remains due during grace, but is not reported late and attracts no late fee yet.

### Main-menu scenario

Tenant `tom` submits an application for `RES001`; agent `alice` approves it; `tom` pays `PAY5001` and views the payment history; landlord `john` views the lease; admin generates all reports, exports a report, terminates the lease and views the terminated record; the application exits normally.

The test checks the successful application/approval/payment messages, RM3500 receipt, payment history, landlord lease listing, successful export, termination, persisted TERMINATED display and normal exit. The exported report contains the expected rent and no fake sample arrears.

## Reproduce

Install JDK 21+ and Python 3, then run from the repository root:

```sh
python tests/run_tests.py
```

Logs and a JSON summary are written to `build/test-results/` and excluded from Git.

## Limits

This is functional testing on one Windows development machine, not certification of every menu combination or a clean-machine Windows test. Linux/Codespaces instructions use the same Java compiler and entry point but were not executed in a separate Linux environment. See README for in-memory storage, simulated payments, deposit/termination settlement and other remaining demo limitations.
