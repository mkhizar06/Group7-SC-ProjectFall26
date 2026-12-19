# Admin Management Use Case Black-Box Test Results

**Date:** 2026-12-18
**Command:** `bash test.sh`
**Observed result:** Passed 5 of 5 admin-management tests.

## Results

| Sr.No | Test Case | Observed Result | Pass/Fail |
| --- | --- | --- | --- |
| 1 | Application decision | Persists the selected status and trimmed feedback against the correct student and tracking ID. | PASS |
| 2 | Invalid status | Rejects an unsupported status without repository access. | PASS |
| 3 | Duplicate approved award | Blocks approval when the same student already has an approved award. | PASS |
| 4 | Scholarship save | Validates category and persists valid scholarship details without amount or eligibility fields. | PASS |
| 5 | Open-date boundary | Treats a scholarship as open on its opening date and deadline; excludes expired and future-opening records. | PASS |

## Scope

The public `AdminManagementController` was exercised with fake repositories. Real application decisions and scholarship writes to MySQL, plus Swing screens, remain unverified. Automated test source: `AdminManagementBlackBoxTest.java`.
