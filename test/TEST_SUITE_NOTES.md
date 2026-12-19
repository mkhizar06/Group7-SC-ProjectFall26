# Black-Box Test Suite Notes

**Date:** 2026-12-18

Run the isolated black-box suites with:

```sh
bash test.sh
```

The XAMPP/MySQL login lookup is an optional integration check and is skipped by default, so an unavailable local database does not block the isolated tests. To include it when `Login` is configured and reachable, run:

```sh
RUN_DATABASE_INTEGRATION_TESTS=1 bash test.sh
```

All controller tests use fake/in-memory repositories except the optional login database check. The review-applications workflow is not integrated and is recorded separately as not implemented.
