import controller.StudentDashboardController;
import model.ApplicationFeedbackModel;
import model.ScholarshipApplicationModel;
import model.ScholarshipModel;
import model.StudentDashboardModel;
import model.UserModel;
import repository.ScholarshipApplicationDraftRepository;
import repository.ScholarshipApplicationRepository;
import repository.ScholarshipRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class StudentDashboardBlackBoxTest {
    private static int passed;

    public static void main(String[] args) {
        run("dashboard combines open scholarships, applications, draft, and reminders",
                StudentDashboardBlackBoxTest::loadsDashboard);
        run("dashboard retains usable sample listings when scholarship storage is unavailable",
                StudentDashboardBlackBoxTest::usesSampleListingsOnFailure);
        System.out.println("Passed " + passed + " student dashboard black-box tests.");
    }

    private static void loadsDashboard() {
        LocalDate today = LocalDate.now();
        FakeScholarshipRepository scholarships = new FakeScholarshipRepository();
        scholarships.active.add(scholarship(1, "Open Award", today.minusDays(1), today.plusDays(10)));
        scholarships.active.add(scholarship(2, "Upcoming Award", today.plusDays(5), today.plusDays(20)));
        scholarships.active.add(scholarship(3, "Expired Award", today.minusDays(20), today.minusDays(1)));
        ScholarshipApplicationModel draft = application("Open Award");
        FakeDraftRepository drafts = new FakeDraftRepository(draft);
        FakeApplicationRepository applications = new FakeApplicationRepository();
        applications.rows.add(new ApplicationFeedbackModel("SCH-1234", "Submitted Award", "Merit",
                LocalDateTime.now(), null, "Submitted", ""));

        StudentDashboardModel dashboard = new StudentDashboardController(
                scholarships, drafts, applications).load(student());

        assertEquals(List.of("Open Award"), titles(dashboard.openScholarships));
        assertEquals(2, dashboard.applications.size());
        assertEquals("Draft", dashboard.applications.get(0).status);
        assertEquals("Submitted", dashboard.applications.get(1).status);
        assertSame(draft, dashboard.draft);
        assertEquals(3, dashboard.notifications.size());
        assertEquals("Scholarship deadline", dashboard.notifications.get(0).type);
        assertEquals("Saved application", dashboard.notifications.get(1).type);
        assertEquals("Scholarship opening", dashboard.notifications.get(2).type);
        assertEquals("", dashboard.dataNotice);
    }

    private static void usesSampleListingsOnFailure() {
        FakeScholarshipRepository scholarships = new FakeScholarshipRepository();
        scholarships.failure = new SQLException("offline");
        StudentDashboardModel dashboard = new StudentDashboardController(
                scholarships, new FakeDraftRepository(null), new FakeApplicationRepository()).load(student());

        assertEquals(1, dashboard.openScholarships.size());
        assertEquals("Need-Based BS Aid", dashboard.openScholarships.get(0).title);
    }

    private static List<String> titles(List<ScholarshipModel> scholarships) {
        List<String> titles = new ArrayList<>();
        for (ScholarshipModel scholarship : scholarships) titles.add(scholarship.title);
        return titles;
    }

    private static ScholarshipModel scholarship(int id, String title, LocalDate openingDate,
            LocalDate deadline) {
        return new ScholarshipModel(id, title, "Need", "BS", "Description", "Eligible students",
                10000, openingDate, deadline);
    }

    private static ScholarshipApplicationModel application(String title) {
        return new ScholarshipApplicationModel("Student", "REG-1", "student@example.edu",
                "03001234567", "3.5", "Need", title, "Below PKR 60,000", "Statement", List.of());
    }

    private static UserModel student() {
        return new UserModel("student@example.edu", "Student", "Student", "REG-1");
    }

    private static void run(String name, Runnable test) {
        test.run();
        passed++;
        System.out.println("PASS: " + name);
    }

    private static void assertSame(Object expected, Object actual) {
        if (expected != actual) throw new AssertionError("expected identical object instance");
    }

    private static void assertEquals(Object expected, Object actual) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError("expected <" + expected + "> but was <" + actual + ">");
        }
    }

    private static final class FakeScholarshipRepository extends ScholarshipRepository {
        private final List<ScholarshipModel> active = new ArrayList<>();
        private SQLException failure;

        @Override
        public List<ScholarshipModel> findActive() throws SQLException {
            if (failure != null) throw failure;
            return new ArrayList<>(active);
        }

        @Override
        public List<ScholarshipModel> findDemoScholarships() {
            LocalDate today = LocalDate.now();
            return List.of(scholarship(10, "Need-Based BS Aid", today.minusDays(5), today.plusDays(30)),
                    scholarship(11, "Merit Excellence Award", today.plusDays(10), today.plusDays(45)));
        }
    }

    private static final class FakeDraftRepository extends ScholarshipApplicationDraftRepository {
        private final ScholarshipApplicationModel draft;

        private FakeDraftRepository(ScholarshipApplicationModel draft) {
            this.draft = draft;
        }

        @Override
        public ScholarshipApplicationModel load(String registrationNumber) {
            return draft;
        }
    }

    private static final class FakeApplicationRepository extends ScholarshipApplicationRepository {
        private final List<ApplicationFeedbackModel> rows = new ArrayList<>();

        @Override
        public List<ApplicationFeedbackModel> findByStudent(String registrationNumber) {
            return rows;
        }
    }
}
