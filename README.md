# ScholarsHome — Scholarship Management System

**Course:** CS-322 Software Construction  
**University:** Quaid-i-Azam University, Islamabad  
**Team Members:** Mohammad Khizar & Ahsan Ali  
**Supervisor:** Dr. Onaiza Maqbool

The SRS document for this project is available in this repository.

---

## Features

### Student Features
- **Authentication & Registration**: Role-based login (`Student` / `Admin`) with `.qau.edu.pk` email validation, PBKDF2 (`v1$`) password hashing, and 3-attempt lockout protection.
- **Scholarship Browsing**: View active scholarships loaded from MySQL, filter by category (`Need` / `Merit`) or academic program (`BS`, `MS/MPhil`, `PhD`), and inspect deadlines and descriptions.
- **Scholarship Application**:
  - Dynamic scholarship selector populated from active database listings.
  - Conditional **Monthly Family Income** field shown only for `Need`-based scholarships.
  - Live syntax + DNS domain verification for email, phone number (`03XXXXXXXXX` / `+92`), and CGPA (`0.0–4.0`).
  - **Document Upload & Removal**: Attach multiple supporting documents (`PDF`, `DOCX`, `JPG`, `PNG`), stored under `uploads/application-documents/<regNo>/`, with ability to remove selected attachments.
  - **Auto-Save & Manual Drafts**: Automatically saves progress to `scholarship_application_draft` and `application_draft_document` so students can resume later.
  - **Submission Guards**: Prevents duplicate applications for the same scholarship or re-applying after receiving an `Approved` award, and generates a unique `SCH-XXXX` tracking ID.
- **Application Feedback & Notifications**: Track submitted applications, view committee status (`Submitted`, `Under Review`, `Shortlisted`, `Approved`, `Rejected`) and feedback, and receive deadline/opening reminders.

### Admin Features
- **Administrator Dashboard**: Overview of total applications, pending reviews, approved awards, and open scholarships.
- **Manage Scholarships**: Create and edit scholarship advertisements (title, category, program, opening date, deadline, description) with automatic `created_at` timestamps.
- **Applications Review**: Filter student applications by status, inspect applicant details, open attached documents directly from disk, and publish committee decisions/feedback (enforcing the single-approved-award policy).

---

## Tech Stack

- **Desktop Application**: Java (JDK 17+), Java Swing (`src/view/`, `src/Theme/Theme.java`)
- **Database**: MySQL / MariaDB (`Login` database via XAMPP / phpMyAdmin)
- **Database Driver**: MySQL Connector/J (`lib/mysql-connector-j-26.10.0.jar`)
- **Web UI Prototype**: React 19, TypeScript, Vite, Tailwind CSS (`src/Theme/scholarshome/`)
- **Testing**: Java Black-Box Test Suites (`test/*BlackBoxTest.java`)

---

## Complete MVC Flow

The application strictly separates **View**, **Controller**, **Model**, and **Repository** layers:

- **1. View (`src/view/**`) — Presentation & User Input**
  - Renders Swing screens (`LoginView`, `MainFrame`, `ScholarshipAdsView`, `ApplyForScholarshipView`, `FeedbackView`, `NotificationsView`, `AdminOverviewView`, `AdminApplicationsView`, `AdminScholarshipsView`).
  - Captures user actions (button clicks, form submissions, filter selections) and delegates them to Controllers via listeners/callbacks.
  - Never executes SQL or connects to MySQL directly.

- **2. Controller (`src/controller/**`) — Coordination & Business Rules**
  - `LoginController` & `SignupController`: Normalize emails, validate `.qau.edu.pk` format, enforce password rules, track failed login attempts, and coordinate account creation/authentication.
  - `ScholarshipSystemController`: Manages active user session, screen navigation (`showDashboard`, `browseScholarships`, `startApplication`, `resumeDraft`, `viewFeedback`, `viewNotifications`), and logout.
  - `ScholarshipController`: Refreshes active scholarships from the repository and applies category/program/search filters.
  - `ApplicationController`: Validates email syntax/DNS, phone, and CGPA; manages draft lifecycle (`saveDraft`, `loadDraft`, `deleteDraft`); enforces single-award and duplicate-application rules; generates unique `SCH-XXXX` tracking IDs; and submits applications.
  - `AdminManagementController`: Validates scholarship edits/date windows, enforces the single-approved-award policy, and publishes committee decisions/feedback.

- **3. Model (`src/model/**`) — Domain Data & Security**
  - Immutable/structured domain objects: `UserModel`, `UserAccountModel`, `ScholarshipModel`, `ScholarshipApplicationModel`, `SubmittedDocument`, `ApplicationFeedbackModel`, `StudentNotificationModel`, `AdminApplicationModel`, `AdminScholarshipModel`.
  - `PasswordHasher`: Generates salted PBKDF2-HMAC-SHA256 (`v1$`) hashes and verifies passwords in constant time.

- **4. Repository (`src/repository/**`) — Persistence & File Storage**
  - `DatabaseConnection`: Central JDBC connection provider (`APP_DB_URL`, `APP_DB_USER`, `APP_DB_PASSWORD`, defaulting to `jdbc:mysql://localhost:3306/Login`, `root`, empty password).
  - `UserRepository`, `ScholarshipRepository`, `ScholarshipApplicationRepository`, `ScholarshipApplicationDraftRepository`: Execute parameterized `PreparedStatement` queries against MySQL and map `ResultSet` rows back into Models.
  - `EmailDomainRepository`: Performs DNS (`MX`/`A`/`AAAA`) lookups for email domain verification.
  - `ApplicationDocumentStorage`: Copies uploaded files into `uploads/application-documents/<regNo>/`, opens them for admin review, and cleans up removed attachments.

- **5. Round-Trip Data Flow**
  - **User Action → View → Controller (validation & rules) → Repository (JDBC/SQL) → MySQL (`Login` DB) → Model → Controller → View (UI update)**.

---

## How to Run Locally

### 1. Prerequisites
- **Java JDK 17+** (`javac`, `java`)
- **MySQL / MariaDB** (e.g., XAMPP) running on `localhost:3306`
- *(Optional, for Web UI prototype)* **Node.js 18+** and **npm**

### 2. Database Setup
1. Start MySQL (e.g., via XAMPP Control Panel).
2. Run [database/schema.sql](file:///home/khizar007/Desktop/ScholarsHome/database/schema.sql) in **phpMyAdmin** or via CLI:
   ```bash
   mysql -h 127.0.0.1 -P 3306 -u root < database/schema.sql
   ```
3. *(If upgrading an existing database)* Run the migration scripts in order:
   ```bash
   mysql -h 127.0.0.1 -P 3306 -u root < database/migrate_login_account_columns.sql
   mysql -h 127.0.0.1 -P 3306 -u root < database/migrate_application_document_storage.sql
   mysql -h 127.0.0.1 -P 3306 -u root < database/migrate_align_schema.sql
   ```
4. *(Optional)* Seed sample scholarship advertisements:
   ```bash
   mysql -h 127.0.0.1 -P 3306 -u root < database/seed_scholarship_ads.sql
   ```

### 3. Environment Variables (Optional)
By default, the app connects to `jdbc:mysql://localhost:3306/Login` as `root` with an empty password. Override with:
```bash
export APP_DB_URL="jdbc:mysql://localhost:3306/Login"
export APP_DB_USER="root"
export APP_DB_PASSWORD=""
export APP_UPLOAD_DIR="uploads/application-documents"
```

### 4. Compile & Run the Java Desktop App
```bash
./run.sh
```
*(Or manually compile `src/` with `lib/mysql-connector-j-26.10.0.jar` on the classpath and run `Main`.)*

### 5. Run Black-Box Tests
```bash
mkdir -p /tmp/scholarshome-check
find src test -name '*.java' > /tmp/scholarshome-sources.txt
javac -cp lib/mysql-connector-j-26.10.0.jar -d /tmp/scholarshome-check @/tmp/scholarshome-sources.txt
java -cp /tmp/scholarshome-check:lib/mysql-connector-j-26.10.0.jar LoginControllerBlackBoxTest
java -cp /tmp/scholarshome-check:lib/mysql-connector-j-26.10.0.jar SignupControllerBlackBoxTest
java -cp /tmp/scholarshome-check:lib/mysql-connector-j-26.10.0.jar StudentApplicationBlackBoxTest
java -cp /tmp/scholarshome-check:lib/mysql-connector-j-26.10.0.jar AdminManagementBlackBoxTest
java -cp /tmp/scholarshome-check:lib/mysql-connector-j-26.10.0.jar StudentDashboardBlackBoxTest
```

### 6. Run the Web UI Prototype (Optional)
```bash
cd src/Theme/scholarshome
npm install
npm run dev
```

---

## GitHub Repository
https://github.com/mkhizar06/Group7-SC-ProjectFall26
