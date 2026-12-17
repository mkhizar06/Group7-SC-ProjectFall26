# Login Use Case Black-Box Test Results

**Date:** 2026-12-16  
**Command:** `bash test.sh`  
**Observed result:** Passed 9 of 9 login tests and 7 of 7 signup tests.

## Results

| Sr.No | Test Case | Observed Result | Pass/Fail |
| --- | --- | --- | --- |
| 1 | Missing email and/or password | Rejected with the required-credentials message; repository was not queried. | PASS |
| 2 | Malformed email | Rejected with the valid-email message; repository was not queried. | PASS |
| 3 | Unknown account | Rejected; reports 2 attempts remaining. | PASS |
| 4 | Incorrect password and incorrect role | Each is rejected and consumes one attempt. | PASS |
| 5 | Email normalization | Surrounding spaces and uppercase letters are accepted for a matching account. | PASS |
| 6 | Three consecutive failed attempts | Third failure locks login; subsequent correct credentials are rejected without another repository lookup. | PASS |
| 7 | Successful login resets failed attempts | After two failures and a successful login, the next failure reports 2 attempts remaining. | PASS |
| 8 | Repository/database error | Error message is returned; the error does not consume an attempt. | PASS |
| 9 | XAMPP database rejects an unknown account | Login lookup against the configured `Login` database rejects a generated, non-existent email and reports 2 attempts remaining. | PASS |
| 10 | Valid signup normalizes email | Trims the name and registration number, normalizes email, and submits valid details. | PASS |
| 11 | Required name | Blank name is rejected before repository access. | PASS |
| 12 | Invalid email | Malformed email is rejected before repository access. | PASS |
| 13 | Registration number format | A registration number containing spaces is rejected before repository access. | PASS |
| 14 | Password length and confirmation | Passwords shorter than 8 characters and mismatched confirmations are rejected. | PASS |
| 15 | Duplicate email | Repository duplicate response is shown as an existing-account error. | PASS |
| 16 | Password hashing | Hashed password fits the existing database column, verifies correctly, rejects an incorrect password, and preserves legacy password matching. | PASS |

## Scope

Cases 1-9 exercise login behavior through the public controller; cases 1-8 use a fake repository and case 9 performs a read-only lookup against configured XAMPP MariaDB/MySQL. Cases 10-16 exercise signup validation and password hashing using a fake repository. No signup row was inserted into the live database, so the repository's real insert path and successful authentication using a newly registered account were not integration-tested. The Swing screen was compiled but not manually exercised.
