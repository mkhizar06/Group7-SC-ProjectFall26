# Merit Calculation Use Case Black-Box Test Results

**Date:** 2026-12-18
**Command:** `bash test.sh`
**Observed result:** Passed the available merit-eligibility scenario.

## Results

| Sr.No | Test Case | Observed Result | Pass/Fail |
| --- | --- | --- | --- |
| 1 | Merit-eligible advertisements | Includes published ads with a deadline before today; excludes current, unpublished, and null entries. | PASS |

## Scope

The `MeritCalculationModel` eligibility query was tested with in-memory data. This use case currently selects eligible advertisements only; award calculations, confirmed merit/need formulas, persistence, and the Swing screen are not implemented or integration-tested. Automated test source: `ScholarshipAdvertisementUseCasesBlackBoxTest.java`.
