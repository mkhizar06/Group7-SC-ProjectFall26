# Group7-SC-ProjectFall26


# Scholarship Management System

**Course:** CS-322 Software Construction  
**University:** Quaid-i-Azam University, Islamabad  
**Team Members:** Mohammad Khizar & Ahsan Ali  
**Supervisor:** Dr. Onaiza Maqbool

The SRS document for this project is available in this repository.

## MVC communication and responsibilities

The **Controller** coordinates each screen (View), its use-case Model, and persistence. A View gathers input and renders results; it calls a Controller through a listener rather than issuing SQL. The Controller asks Models to validate or apply domain rules, calls a repository when data must be read or saved, then returns a result for the View to display.

### Use-case package layout

| Layer | Use-case packages | Responsibility |
| --- | --- | --- |
| `controller` | `application`, `home`, `advertise`, `browse`, `manage`, `review`, `merit` | Bootstrap, navigation, and coordination for each admin screen. |
| `model` | `advertise`, `browse`, `manage`, `review`, `merit` | Advertisement rules, filter/edit data, application data shape, and merit eligibility. |
| `view` | `home`, `advertise`, `browse`, `manage`, `review`, `merit`, `shared` | Screen layout, input collection, and result presentation. |
| `repository` | `advertisements` | Shared scholarship-advertisement storage contract and implementations. |

`ScholarshipAdvertisementModel` is the shared domain entity used by advertise, browse, manage, and merit; those use cases should not keep duplicate copies of the same scholarship. The browse Model applies listing criteria, the manage Model carries editable fields, and the advertise Model owns validation rules. `ScholarshipApplicationModel` describes the review data shown by the admin UI, but application persistence is not connected yet. `MeritCalculationModel` selects currently eligible advertisements; application records and confirmed merit/need formulas are not available, so it does not calculate awards. The home menu and shared date-picker are UI/navigation concerns and do not need separate domain Models.

### Advertisement publishing sequence

```mermaid
sequenceDiagram
    actor Admin as Scholarship Administrator
    participant Home as ScholarshipHomeView
    participant HomeController as ScholarshipHomeController
    participant Controller as AdvertiseScholarshipController
    participant View as AdvertiseScholarshipView
    participant Model as ScholarshipAdvertisementModel
    participant Validator as ScholarshipAdvertisementValidator
    participant Repository as ScholarshipAdvertisementRepository
    participant JDBC as JdbcScholarshipAdvertisementRepository
    participant Connection as DatabaseConnection
    database DB as Login on XAMPP MariaDB

    Admin->>Home: Select "Advertise Scholarship"
    Home->>HomeController: onAdvertiseScholarship()
    HomeController->>Controller: create controller and show()
    Controller->>View: Open form with publish callback
    Admin->>View: Enter details and submit
    View->>Model: Create advertisement Model
    View->>Controller: publish(Model)
    Controller->>Validator: Validate required fields, selections, lengths, and dates
    alt Invalid input
        Validator-->>Controller: Validation message
        Controller-->>View: Error message
        View-->>Admin: Display validation error
    else Valid input
        Validator-->>Controller: Valid
        Controller->>Model: publish()
        Controller->>Repository: save(Model)
        Note over Repository,JDBC: JDBC repository is the configured implementation
        Repository->>JDBC: Insert new advertisement
        JDBC->>Connection: getConnection()
        Connection->>DB: Connect using configured URL and user environment
        DB-->>Connection: JDBC connection
        Connection-->>JDBC: Connection
        JDBC->>DB: INSERT scholarship
        alt Save succeeds
            DB-->>JDBC: Generated advertisement ID
            JDBC-->>Repository: Save complete
            Repository-->>Controller: Success
            Controller-->>View: Empty error result
            View-->>Admin: Show success and close form
        else Database error
            DB-->>JDBC: SQL error
            JDBC-->>Repository: DatabaseAccessException
            Repository-->>Controller: Save failed
            Controller->>Model: Restore unpublished state
            Controller-->>View: Error message
            View-->>Admin: Display save error
        end
    end
```

In short: **View → Controller → Model validation/state change → Repository → JDBC/Database**, then the result travels back **Controller → View → Administrator**. The View does not connect to MySQL.

### Admin use cases

| Use case | Controller | Model | View |
| --- | --- | --- | --- |
| Advertise scholarship | `controller.advertise.AdvertiseScholarshipController` | `model.advertise.ScholarshipAdvertisementModel`, `ScholarshipAdvertisementValidator` | `view.advertise.AdvertiseScholarshipView` |
| Browse available/previous scholarships | `controller.browse.ScholarshipAdvertisementsController` | Shared advertisement Model, `model.browse.ScholarshipAdvertisementFilterModel` | `view.browse` |
| Manage scholarship ads | `controller.manage.ManageScholarshipAdsController` | Shared advertisement Model, `model.manage.ScholarshipAdvertisementEditModel` | `view.manage.ManageScholarshipAdsView` |
| Review applications | `controller.review.ReviewApplicationsController` | `model.review.ScholarshipApplicationModel` | `view.review.ReviewApplicationsView` |
| Calculate merit | `controller.merit.CalculateMeritController` | `model.merit.MeritCalculationModel` and shared advertisement Model | `view.merit.CalculateMeritView` |

Review and merit screens are present, but application repositories, award-result persistence, and stakeholder-confirmed merit rules are not implemented. Student-side apply/track use cases are outside this admin-side application scope.

### Database connection

`src/repository/DatabaseConnection.java` is the canonical JDBC provider. `src/database/DatabaseConnection.java` delegates to it for compatibility, so all repositories use the same URL and credentials. By default, the entire application uses the `Login` database at `jdbc:mysql://localhost:3306/Login`; set `APP_DB_URL`, `APP_DB_USER`, and `APP_DB_PASSWORD` to match the XAMPP MariaDB connection. `run.bat` refreshes these settings from the Windows user environment before launch. The student account, scholarship, application, feedback, and admin advertisement features all share this database. Run `database/schema.sql` against `Login` before launching. Scholarship advertisements use title, category, program, description, opening date, deadline, and publication status; they do not require amount or eligibility fields.

The `repository.advertisements.ScholarshipAdvertisementRepository` interface is the storage boundary used by Controllers. `JdbcScholarshipAdvertisementRepository` is the MySQL implementation; `InMemoryScholarshipAdvertisementRepository` is an in-memory implementation for tests or development.

## Naming conventions

- Package names are lowercase and nest each use case under its layer, such as `controller.advertise`, `model.review`, and `view.merit`.
- Public classes and interfaces use `UpperCamelCase`; file names match public class names.
- Model and UI helper names use role suffixes where helpful, such as `ScholarshipAdvertisementModel`, `ScholarshipAdvertisementValidator`, and `CalendarDatePickerView`.
- Methods and variables use `lowerCamelCase`; constants use `UPPER_SNAKE_CASE`.
- Listener interfaces describe View-to-Controller callbacks; repository interfaces describe the persistence contract.
## Architecture

The application's Java source folders are grouped under `src/`. It follows MVC with separate model, view, controller, and repository layers:

- `src/model/` contains users, scholarships, and application submission data.
- The Swing views are in `src/view/login/`, `src/view/viewscholarship/`, `src/view/applyforscholarship/`, and `src/view/studentactivity/`.
- `src/controller/` handles authentication, application validation/submission, scholarship filtering, student activity, and screen navigation.
- `src/repository/` provides database-backed user lookup, active scholarship queries, email-domain lookup, and application/draft persistence.
- `src/Theme/` contains shared Swing styling.

Compile the complete application and start the login workflow with:

```sh
./run.sh
```

The application uses the `Login` database for login, scholarships, applications, feedback, drafts, and admin advertisements. Set `APP_DB_URL`, `APP_DB_USER`, and `APP_DB_PASSWORD` for your MySQL connection. The defaults are `jdbc:mysql://localhost:3306/Login`, user `root`, and an empty password. `LOGIN_DB_URL` and legacy `LOGIN_DB_*` / `SCHOLARSHIP_DB_USER` / `SCHOLARSHIP_DB_PASSWORD` variables are accepted as fallbacks; all repositories still use the same selected database URL. The scholarship table starts empty and needs scholarship rows before database-backed browsing shows results.

Run `database/schema.sql` in phpMyAdmin or the MySQL client to create the `Login` database and the six tables shown in the project setup screenshot: `Login`, `scholarship`, `scholarship_application`, `application_document`, `scholarship_application_draft`, and `application_draft_document`. Existing tables are left unchanged by `CREATE TABLE IF NOT EXISTS`; the `Login` account table is created only when absent. If you already created the earlier version of this schema, run `database/migrate_login_account_columns.sql` once to rename `account_id` to `ID` and add `Created_At`, and run `database/migrate_application_document_storage.sql` once to add attachment paths to existing document tables. If your existing `scholarship` table has the old `eligibility` or `amount` columns, run `database/migrate_legacy_scholarship_attributes.sql` once; it preserves existing values and makes the old columns optional. Back up the database before applying schema changes.

The `scholarship` table stores title, category, program, description, opening date, deadline, and publication status; the application does not collect or require scholarship amount or eligibility columns. Admin management uses this table for scholarship listings and edits, and `scholarship_application` plus `application_document` to review applications and save decisions/feedback. Application submission, student tracking, and drafts also use those same tables; do not create a second admin-only copy of them. Uploaded files are copied into `uploads/application-documents` and their paths are stored with the document names; set `APP_UPLOAD_DIR` to use a different storage location. The admin review screen can open persisted attachments from that location. For Khizar's and your separate development databases, each person can run this same schema on their own MySQL server; keep schema changes in version control and coordinate shared-table changes before merging.

## GitHub Repository
https://github.com/mkhizar06/Group7-SC-ProjectFall26
