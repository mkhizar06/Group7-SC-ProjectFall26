# Student Dashboard Use Case Black-Box Test Results

**Date:** 2026-12-18
**Command:** `bash test.sh`
**Observed result:** Passed 2 of 2 dashboard tests.

## Results

| Sr.No | Test Case | Observed Result | Pass/Fail |
| --- | --- | --- | --- |
| 1 | Dashboard aggregation | Includes currently open scholarships, a saved draft, a submitted application, and deadline/opening reminders in newest-first order; excludes not-yet-open and expired scholarships from the open list. | PASS |
| 2 | Scholarship storage unavailable | Dashboard retains the sample open scholarship listing when active scholarship lookup fails. | PASS |

## Scope

The public `StudentDashboardController.load` path was exercised with fake scholarship, draft, and application repositories. Database-backed dashboard data and Swing rendering were not tested. Automated test source: `StudentDashboardBlackBoxTest.java`.
