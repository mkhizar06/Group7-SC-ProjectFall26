# Student Scholarship Browse Use Case Black-Box Test Results

**Date:** 2026-12-18
**Command:** `bash test.sh`
**Observed result:** Passed 3 of 3 student-browse tests.

## Results

| Sr.No | Test Case | Observed Result | Pass/Fail |
| --- | --- | --- | --- |
| 1 | Active scholarship filtering | Category, program, and case-insensitive trimmed search return the matching scholarship. | PASS |
| 2 | Database-unavailable fallback | Shows the two sample scholarships and a database-unavailable status when active lookup fails. | PASS |
| 3 | Result isolation | Clearing the returned visible-results list does not mutate controller state. | PASS |

## Scope

The public student `ScholarshipController` was tested against a fake repository, including a simulated SQL exception. No live scholarship rows were read. Automated test source: `StudentScholarshipBrowseBlackBoxTest.java`.
