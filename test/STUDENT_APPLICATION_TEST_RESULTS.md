# Student Application Use Case Black-Box Test Results

**Date:** 2026-12-18
**Command:** `bash test.sh`
**Observed result:** Passed 5 of 5 student-application tests.

## Results

| Sr.No | Test Case | Observed Result | Pass/Fail |
| --- | --- | --- | --- |
| 1 | Email, phone, and CGPA rules | Accepts valid formats and rejects malformed email, phone, out-of-range CGPA, and non-numeric CGPA. | PASS |
| 2 | Email-domain lookup | Delegates both positive and negative domain checks to the configured repository boundary. | PASS |
| 3 | Draft lifecycle | Saves, loads, and deletes a draft; blank registration numbers safely return no draft or skip deletion. | PASS |
| 4 | Application submission | Returns a `SCH-####` tracking ID and submits the applicant data under the registration number. | PASS |
| 5 | Feedback retrieval and saving | Reads student submissions and forwards status and feedback details to persistence. | PASS |

## Scope

The public `ApplicationController` was exercised with fake domain, draft, and application repositories. Submission, draft, and feedback database transactions and file storage were not integration-tested. Automated test source: `StudentApplicationBlackBoxTest.java`.
