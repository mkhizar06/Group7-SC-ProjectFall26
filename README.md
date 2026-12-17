# Group7-SC-ProjectFall26


# Scholarship Management System

**Course:** CS-322 Software Construction  
**University:** Quaid-i-Azam University, Islamabad  
**Team Members:** Mohammad Khizar & Ahsan Ali  
**Supervisor:** Dr. Onaiza Maqbool

The SRS document for this project is available in this repository.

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
