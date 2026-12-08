# Group7-SC-ProjectFall26


# Scholarship Management System

**Course:** CS-322 Software Construction  
**University:** Quaid-i-Azam University, Islamabad  
**Team Members:** Mohammad Khizar & Ahsan Ali  
**Supervisor:** Dr. Onaiza Maqbool

The SRS document for this project is available in this repository.

## Architecture

The application follows MVC with separate model, view, controller, and repository layers:

- `model/` contains users, scholarships, and application submission data.
- The Swing views are in `LoginScreen/`, `ViewScholarshipAds/`, and `ApplyForScholarshipScreen/`.
- `controller/` handles authentication, application validation/submission, scholarship filtering, and screen navigation.
- `repository/` provides demo user lookup, active scholarship database access, and email-domain lookup.
- `Theme/` and `Source/` contain shared Swing styling and window-launch utilities.

Compile the complete application and start the login workflow with:

```sh
mkdir -p out
javac -d out $(find . -name '*.java' -print)
java -cp out LoginScreen.Main
```

Scholarship database settings can be supplied through `SCHOLARSHIP_DB_URL`, `SCHOLARSHIP_DB_USER`, and `SCHOLARSHIP_DB_PASSWORD`. The default connection targets a local MySQL database named `scholarship_db`; sample scholarships are shown if it is unavailable. Login accounts remain demo data, and application submissions currently generate a tracking ID without database persistence.

## GitHub Repository
https://github.com/mkhizar06/Group7-SC-ProjectFall26
