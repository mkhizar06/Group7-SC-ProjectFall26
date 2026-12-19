# Admin Advertisement Browse Use Case Black-Box Test Results

**Date:** 2026-12-18
**Command:** `bash test.sh`
**Observed result:** Passed the available admin advertisement browse scenario.

## Results

| Sr.No | Test Case | Observed Result | Pass/Fail |
| --- | --- | --- | --- |
| 1 | Available and previous filters | Published, unexpired ads match available criteria; published expired ads match previous criteria; unpublished ads are excluded. Title, category, and program criteria are applied. | PASS |

## Scope

The public `ScholarshipAdvertisementsController.filter` callback was exercised with in-memory advertisement models. Repository-backed list loading and both Swing listing screens were not opened. Automated test source: `ScholarshipAdvertisementUseCasesBlackBoxTest.java`.
