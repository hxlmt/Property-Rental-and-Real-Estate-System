# Property Rental and Real Estate System

A Java console application for an academic property rental workflow. It supports admin, agent, tenant and landlord menus.

## Download and Run on Windows

[Download the latest Windows version](https://github.com/hxlmt/Property-Rental-and-Real-Estate-System/releases/latest)

1. Under **Assets**, download `Property-Rental-Windows-x64.zip`.
2. Extract the entire ZIP.
3. Double-click `PropertyRental.exe`.

Java is included. No separate Java installation or compiler is required.

Keep `PropertyRental.exe`, `app/`, `runtime/`, `licenses/` and `README.txt` together.

Demo login: `admin / admin123`.

Records reset when the application exits. Payments are simulated.

## Features

- Register and log in with role-specific menus.
- Add, list, edit and delete residential and commercial properties.
- Search available properties by budget, location and type.
- Submit, update and cancel viewing requests and rental applications.
- Approve or reject applications; rental approval creates a lease and monthly payment records.
- View leases and payment history by tenant, agent or landlord; administrators can terminate leases.
- Simulate rent payments, apply agreed late fees after the grace period, and prevent duplicate payments.
- Generate occupancy, agent performance, overdue and revenue reports; export reports as UTF-8 text.

## Requirements for Building from Source

- JDK 21 or newer, with `java`, `javac` and `jar` on PATH.
- No Maven, Gradle, database or third-party Java dependencies.
- Python 3 is optional and used only for the automated test runner.

## Build and Run from Source on Windows

Extract the source package, then double-click `build.bat` followed by `run.bat`, or run these from a terminal in the project folder:

```bat
build.bat
run.bat
```

If you change Java source files, run `build.bat` again before launching.

## Run in Codespaces, Linux or macOS

Use a JDK 21+ environment. From the repository root:

```sh
mkdir -p build/classes
javac --release 21 -encoding UTF-8 -d build/classes *.java
java -cp build/classes models.Main
```

The Java files remain at the repository root and declare `package models`; `-d` creates the correct package directories. Running `java Main` will not work.

## Demo accounts

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Agent | `alice` or `bob` | `123` |
| Tenant | `tom`, `lisa`, `david` or `emma` | `123` |
| Landlord | `john`, `sarah` or `mike` | `123` |

## Example workflow

1. Log in as `tom`. Select **6**, choose an available property ID, and submit a rental application. Log out with **0**.
2. Log in as `alice`. Select **6**, enter the application ID, approve it, and enter the lease dates and payment terms. Log out.
3. Log in as `tom`. Select **12** and enter a payment ID shown on screen. Select **11** to view payment history.
4. Log in as `john` to view leases for his properties, or as `admin` to view records and generate/export reports using **10**.

Application dates use `DD/MM/YYYY`; lease agreement dates use `YYYY-MM-DD`.

## Calculation and demo limits

- All records are stored in memory and reset when the application exits. Exported text reports are the only saved output.
- Payments are simulations: there is no payment gateway, banking integration or automatic collection.
- Passwords are held as plain text in memory, and registration allows selecting an admin role. This is a classroom demonstration, not a production access-control system.
- The lease end date is inclusive. A bill is generated at the start and each monthly anniversary on or before that date. For 12 bills from 1 January, use 31 December as the end date. An end date of 1 January the following year includes a thirteenth bill.
- Month-end billing uses the original start day, clamped to the length of each month. Grace days delay the late fee, not the contractual due date.
- Collected-rent and commission reports use base rent; receipt totals and paid-to-date totals include any late fee. Outstanding balances include applicable fees. The revenue report groups paid base rent by its billing month, rather than the bank receipt month.
- Deposits are lease metadata; the system does not track deposit payments or refunds. Termination releases the property but keeps existing bill records; it does not calculate refunds or cancel future bills.
- The payment menu lists active leases. Historical records remain viewable, but settlement of terminated/expired leases is not implemented in that menu.
- Automatic property availability after lease expiry, financial proration, advanced property-to-lease editing restrictions, and multi-user concurrency are not implemented.

## Tests

```sh
python tests/run_tests.py
```

This compiles the real source, runs 19 workflow/regression scenarios and one complete main-menu scenario with 10 output checkpoints and a real report export. Results are written under `build/test-results/`. See [test results](docs/TEST-RESULTS.md) and [upload steps](UPLOAD-STEPS.md).

Original author comments in the Java source are retained. No new project license has been assigned.
