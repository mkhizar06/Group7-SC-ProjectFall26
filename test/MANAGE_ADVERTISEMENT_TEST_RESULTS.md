# Manage Scholarship Advertisements Use Case Black-Box Test Results

**Date:** 2026-12-18
**Command:** `bash test.sh`
**Observed result:** Passed 3 of 3 management scenarios.

## Results

| Sr.No | Test Case | Observed Result | Pass/Fail |
| --- | --- | --- | --- |
| 1 | Edit and publication lifecycle | Updates saved fields, unpublishes, republishes, and deletes the selected advertisement. | PASS |
| 2 | Persistence rollback | Failed edit restores prior values; failed unpublish restores the published state. | PASS |
| 3 | Stale selection | An advertisement missing from repository storage is rejected without changing its state. | PASS |

## Scope

The public `ManageScholarshipAdsController` callbacks were exercised with in-memory and failure-injecting repositories. JDBC updates/deletes and Swing interaction were not integration-tested. Automated test source: `ScholarshipAdvertisementUseCasesBlackBoxTest.java`.
