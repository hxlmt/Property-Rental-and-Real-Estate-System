"""Compile and exercise real Java workflows; requires JDK 21+ and Python 3."""
from pathlib import Path
from datetime import date, timedelta
import json
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "build" / "test-classes"
LOG = ROOT / "build" / "test-results"
OUT.mkdir(parents=True, exist_ok=True)
LOG.mkdir(parents=True, exist_ok=True)

def run(command, **kwargs):
    result = subprocess.run(command, text=True, encoding="utf-8", errors="replace",
                            capture_output=True, timeout=90, **kwargs)
    if result.returncode:
        raise RuntimeError(f"Command failed: {command}\n{result.stdout}\n{result.stderr}")
    return result.stdout

run(["javac", "-encoding", "UTF-8", "-d", str(OUT),
     *map(str, ROOT.glob("*.java")), str(ROOT / "tests" / "WorkflowTests.java")])
output = run(["java", "-Dfile.encoding=UTF-8", "-cp", str(OUT), "models.WorkflowTests"], cwd=ROOT)
(LOG / "workflow-tests.log").write_text(output, encoding="utf-8")
assert "RESULT: 19 passed, 0 failed" in output
today = date.today()
start = today.isoformat()
end = today.replace(year=today.year + 1).isoformat() if not (today.month == 2 and today.day == 29) else f"{today.year+1}-02-28"
with tempfile.TemporaryDirectory(prefix="property-e2e-", dir=LOG) as folder:
    report = Path(folder) / "report.txt"
    lines = [
        "2", "tom", "123", "6", "RES001", today.strftime("%d/%m/%Y"), "12", "Synthetic E2E", "", "0",
        "2", "alice", "123", "6", "RA001", "1", start, end, "7000", "50", "3", "", "0",
        "2", "tom", "123", "12", "PAY5001", "", "11", "1", "", "0",
        "2", "john", "123", "5", "", "0",
        "2", "admin", "admin123", "10", "5", "", "6", str(report), "", "0",
        "9", "RA-2026001", "Y", "", "7", "", "0", "3"
    ]
    main = run(["java", "-Dfile.encoding=UTF-8", "-cp", str(OUT), "models.Main"],
               cwd=folder, input="\n".join(lines) + "\n")
    (LOG / "main-menu-e2e.log").write_text(main, encoding="utf-8")
    checkpoints = ["APPLICATION SUBMITTED SUCCESSFULLY", "APPLICATION APPROVED", "Payment successful!",
                   "Amount Paid: RM3500.00", "PAYMENT HISTORY", "Total Leases for Your Properties:",
                   "Exported successfully to:", "has been terminated.", "TERMINATED", "Goodbye!"]
    for marker in checkpoints:
        assert marker in main, f"Missing menu checkpoint: {marker}"
    assert "Exception" not in main and "Unexpected error" not in main
    text = report.read_text(encoding="utf-8")
    assert "3500.00" in text and "SAMPLE_001" not in text
    (LOG / "exported-report.txt").write_text(text, encoding="utf-8")
summary = {"workflow_tests": 19, "workflow_failures": 0,
           "main_menu_end_to_end": "passed", "menu_checkpoints": checkpoints,
           "report_export": "passed", "java": run(["java", "--version"]).splitlines()[0]}
(LOG / "results.json").write_text(json.dumps(summary, indent=2), encoding="utf-8")
print("PASS: 19 workflow/regression tests")
print("PASS: main menu end-to-end scenario, 10 output checkpoints and report export")
