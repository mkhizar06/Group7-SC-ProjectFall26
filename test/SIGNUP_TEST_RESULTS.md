# Signup Use Case Black-Box Test Results

**Date:** 2026-12-18
**Command:** `bash test.sh`
**Observed result:** Passed 8 of 8 signup tests.

## Results

| Sr.No | Test Case | Observed Result | Pass/Fail |
| --- | --- | --- | --- |
| 1 | Valid student signup | Trims name and registration number, normalizes email, and sends valid values to the repository. | PASS |
| 2 | Required name | Blank name is rejected before repository access. | PASS |
| 3 | Invalid email | Malformed email is rejected before repository access. | PASS |
| 4 | Registration number format | A registration number containing spaces is rejected before repository access. | PASS |
| 5 | Password validation | Short password and mismatched confirmation are rejected before repository access. | PASS |
| 6 | Duplicate email | Existing-account result is returned when the repository rejects creation. | PASS |
| 7 | Password hashing | Hash fits the current database column, verifies valid input, rejects an incorrect password, and accepts legacy plaintext matching. | PASS |
| 8 | Initial administrator setup | First admin is created; a second initial-admin attempt is blocked. | PASS |

## Scope

These cases exercise the public signup controller using a fake user repository, plus password-hasher behavior. No account was inserted into the configured database; database-backed registration and login with the created account remain unverified. Automated test source: `SignupControllerBlackBoxTest.java`.
