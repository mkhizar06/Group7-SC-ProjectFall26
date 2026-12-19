# Khizar Handoff: Scholarship App and Database

This handoff records the local changes prepared against the `Khizar` branch.
The code changes are committed locally on
`ehhsen/align-scholarship-db-ui`; a patch is included in the WhatsApp package
so Khizar can review or apply them. The separate SQL export shares the database
schema and scholarship advertisements.

## Code changes in the pull request

- Removed scholarship `amount` and `eligibility` fields from the scholarship
  model, admin create/edit screens, and scholarship browse details. Repository
  queries and inserts no longer require those database columns.
- Updated the fresh-install schema to match the scholarship fields actually
  collected by the app. Added a compatibility migration that preserves any
  legacy `amount` and `eligibility` values but makes those columns optional.
- Standardized opening-date and deadline selection on the shared popup
  calendar, including the admin New/Edit Scholarship dialog.
- Added checks/tests for missing dates, past opening dates, and deadlines that
  are not after the opening date.
- Added verification support for the legacy 21-byte password-hash format,
  with a regression test.
- Documented the six-table schema and how the two developers can keep separate
  local databases aligned.

The Advertise and Manage Ads dialogs already used the shared calendar picker;
the admin New/Edit Scholarship dialog now does too.

## Database contents and privacy

`khizar_database_handoff.sql` contains:

- The DDL for the `Login` database and its six application tables.
- Compatibility migrations for previously created account/scholarship table
  columns.
- The scholarship advertisement rows present in the exporting developer's
  local database, imported with `INSERT IGNORE` so existing scholarship IDs
  are not overwritten.

It intentionally does **not** export rows from `Login`, `scholarship_application`,
`application_document`, `scholarship_application_draft`, or
`application_draft_document`. Those tables contain account credentials or
student/applicant personal information. Share schema, not those records or
password hashes. Add any records that are safe and necessary to share manually
after comparing both local databases.

## Import/compare

1. Back up the target `Login` database.
2. In phpMyAdmin, select **Import** and choose `khizar_database_handoff.sql`.
3. Review the existing scholarship rows before importing. `INSERT IGNORE`
   skips rows whose numeric scholarship IDs already exist; compare titles too
   in case each developer assigned different IDs to the same scholarship.
4. Keep each developer's database local. Share future schema changes as SQL
   migrations and review record changes together.

## Local verification

- All Java black-box test suites passed, including scholarship date validation.
- The UI TypeScript check and production build passed.
- Both admin scholarship save paths were exercised against the local MariaDB
  schema without relying on amount or eligibility columns.

## Local-only setup

The exporting developer's local XAMPP connection uses port `3307`. Do not copy
database passwords or environment-variable values into this file or the SQL
export. Each developer should configure their own local MySQL credentials.
