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
    database DB as XAMPP MariaDB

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
        JDBC->>DB: INSERT scholarship_advertisements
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

`src/database/DatabaseConnection.java` is the single JDBC connection provider. The JDBC repository calls `DatabaseConnection.getConnection()`; this keeps the JDBC URL and credential lookup out of Views, Controllers, and Model objects. It connects to the local XAMPP MariaDB database `scholars_home` on `127.0.0.1:3307`. XAMPP uses port 3307 here to avoid conflicting with a separate MySQL 8 installation on port 3306. The application reads `SCHOLARSHOME_DB_USER` and `SCHOLARSHOME_DB_PASSWORD` from the process environment; keep the password out of source control. `run.bat` refreshes these values from the Windows user environment before launch, so it also works from an already-open terminal. If launching directly from an IDE, restart VS Code after changing the variables. Start MySQL from the XAMPP Control Panel before running the application.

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

The application uses the `Login` database for login, scholarships, applications, feedback, and drafts. Set `APP_DB_URL`, `APP_DB_USER`, and `APP_DB_PASSWORD` for your MySQL connection. The defaults are `jdbc:mysql://localhost:3306/Login`, user `root`, and an empty password. For compatibility, `LOGIN_DB_*` and `SCHOLARSHIP_DB_*` environment variables are used as fallbacks. The scholarship table starts empty and needs scholarship rows before database-backed browsing shows results.

The additive MySQL schema is in `database/schema.sql`. It creates `scholarship`, `scholarship_application`, `application_document`, `scholarship_application_draft`, and `application_draft_document` in the existing `Login` database without changing the existing `Login` table. Application submissions, feedback, and drafts are stored in MySQL. Uploaded document names are stored, but the selected files themselves are not copied.

## GitHub Repository
https://github.com/mkhizar06/Group7-SC-ProjectFall26
