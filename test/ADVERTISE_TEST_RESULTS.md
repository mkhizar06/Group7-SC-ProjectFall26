# Advertise Scholarship Use Case Black-Box Test Results

**Date:** 2026-12-18
**Command:** `bash test.sh`
**Observed result:** Passed 3 of 3 advertise tests.

## Results

| Sr.No | Test Case | Observed Result | Pass/Fail |
| --- | --- | --- | --- |
| 1 | Valid advertisement | Valid values are published and saved through the repository. | PASS |
| 2 | Invalid advertisement | Missing title is rejected before persistence and remains unpublished. | PASS |
| 3 | Persistence failure | User-facing error is returned and the publication state is rolled back. | PASS |

## Scope

The public `AdvertiseScholarshipController.publish` action was tested with isolated repositories. JDBC insertion, generated database IDs, and the Swing form were not integration-tested. Automated test source: `ScholarshipAdvertisementUseCasesBlackBoxTest.java`.
