# Student Activity Use Case Black-Box Test Results

**Date:** 2026-12-18
**Command:** `bash test.sh`
**Observed result:** Passed the available student-activity test.

## Results

| Sr.No | Test Case | Observed Result | Pass/Fail |
| --- | --- | --- | --- |
| 1 | Draft and submitted application visibility | Saved draft is listed as Draft with no false submission date; the submitted application remains Submitted. | PASS |

## Scope

This test exercises `StudentActivityController.getFeedback` with fake repositories. Notification generation, live database reads, and the Swing presentation were not exercised by this one existing test. Automated test source: `StudentActivityControllerBlackBoxTest.java`.
