import controller.AdminManagementController;
import model.AdminApplicationModel;
import model.AdminScholarshipModel;
import model.ScholarshipModel;
import repository.ScholarshipApplicationRepository;
import repository.ScholarshipRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class AdminManagementBlackBoxTest {
    private static int passed;

    public static void main(String[] args) {
        run("application decision saves normalized feedback", AdminManagementBlackBoxTest::savesDecision);
        run("invalid application status is rejected", AdminManagementBlackBoxTest::rejectsInvalidStatus);
        run("duplicate approved award is blocked", AdminManagementBlackBoxTest::blocksSecondApprovedAward);
        run("scholarship save validates and normalizes fields", AdminManagementBlackBoxTest::savesScholarship);
        run("scholarship save requires a valid date window",
                AdminManagementBlackBoxTest::requiresValidDateWindow);
        run("open status includes opening and deadline dates", AdminManagementBlackBoxTest::checksOpenDateBoundaries);
        System.out.println("Passed " + passed + " admin management black-box tests.");
    }

    private static void savesDecision() {
        FakeApplicationRepository applications = new FakeApplicationRepository();
        AdminManagementController controller = new AdminManagementController(applications,
                new FakeScholarshipRepository());
        AdminApplicationModel application = application(1, "REG-1", "SCH-1001", "Submitted");

        controller.saveDecision(application, "Under Review", "  Documents checked  ");
        assertEquals("REG-1", applications.savedRegistrationNumber);
        assertEquals("SCH-1001", applications.savedTrackingId);
        assertEquals("Under Review", applications.savedStatus);
        assertEquals("Documents checked", applications.savedFeedback);
    }

    private static void rejectsInvalidStatus() {
        FakeApplicationRepository applications = new FakeApplicationRepository();
        AdminManagementController controller = new AdminManagementController(applications,
                new FakeScholarshipRepository());
        try {
            controller.saveDecision(application(1, "REG-1", "SCH-1001", "Submitted"),
                    "Reviewed", "Feedback");
            throw new AssertionError("expected invalid status to be rejected");
        } catch (IllegalArgumentException expected) {
            assertEquals("Select a valid application status.", expected.getMessage());
        }
        assertEquals(0, applications.feedbackSaves);
    }

    private static void blocksSecondApprovedAward() {
        FakeApplicationRepository applications = new FakeApplicationRepository();
        applications.rows.add(application(1, "REG-1", "SCH-1001", "Submitted"));
        applications.rows.add(application(2, "reg-1", "SCH-2002", "Approved"));
        AdminManagementController controller = new AdminManagementController(applications,
                new FakeScholarshipRepository());

        try {
            controller.saveDecision(applications.rows.get(0), "Approved", "Selected");
            throw new AssertionError("expected duplicate approved award to be rejected");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("already has an approved award"));
            assertTrue(expected.getMessage().contains("SCH-2002"));
        }
        assertEquals(0, applications.feedbackSaves);
    }

    private static void savesScholarship() {
        FakeScholarshipRepository scholarships = new FakeScholarshipRepository();
        AdminManagementController controller = new AdminManagementController(
                new FakeApplicationRepository(), scholarships);
        ScholarshipModel scholarship = scholarship(0, "  Need Support  ", "Need", "BS");

        controller.saveScholarship(scholarship);
        assertEquals(1, scholarships.saved.size());
        assertEquals("Need Support", scholarships.saved.get(0).title);

        ScholarshipModel invalid = scholarship(0, "No category", "Other", "BS");
        try {
            controller.saveScholarship(invalid);
            throw new AssertionError("expected invalid category to be rejected");
        } catch (IllegalArgumentException expected) {
            assertEquals("Select Need or Merit as the category.", expected.getMessage());
        }
        assertEquals(1, scholarships.saved.size());
    }

    private static void requiresValidDateWindow() {
        FakeScholarshipRepository scholarships = new FakeScholarshipRepository();
        AdminManagementController controller = new AdminManagementController(
                new FakeApplicationRepository(), scholarships);
        LocalDate today = LocalDate.now();

        assertScholarshipRejected(controller, scholarship(0, "Missing date", "Need", "BS",
                null, today.plusDays(2)));
        assertScholarshipRejected(controller, scholarship(0, "Reversed dates", "Need", "BS",
                today.plusDays(2), today.plusDays(1)));
        assertEquals(0, scholarships.saved.size());
    }

    private static void assertScholarshipRejected(
            AdminManagementController controller, ScholarshipModel scholarship) {
        try {
            controller.saveScholarship(scholarship);
            throw new AssertionError("expected invalid scholarship dates to be rejected");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("date")
                    || expected.getMessage().contains("Deadline"));
        }
    }

    private static void checksOpenDateBoundaries() {
        LocalDate today = LocalDate.now();
        assertTrue(AdminManagementController.isOpen(scholarship(1, "Open today", "Need", "BS",
                today, today)));
        assertFalse(AdminManagementController.isOpen(scholarship(2, "Expired", "Need", "BS",
                today.minusDays(2), today.minusDays(1))));
        assertFalse(AdminManagementController.isOpen(scholarship(3, "Not started", "Need", "BS",
                today.plusDays(1), today.plusDays(5))));
    }

    private static AdminApplicationModel application(long id, String registrationNumber,
            String trackingId, String status) {
        return new AdminApplicationModel(id, trackingId, registrationNumber, "Student",
                "student@example.edu", "03001234567", "3.5", "Need", "Need Support",
                "Below PKR 60,000", "Statement", LocalDateTime.now(), status, "", List.of());
    }

    private static ScholarshipModel scholarship(int id, String title, String category, String program) {
        return scholarship(id, title, category, program, LocalDate.now(), LocalDate.now().plusDays(10));
    }

    private static ScholarshipModel scholarship(int id, String title, String category,
            String program, LocalDate openingDate, LocalDate deadline) {
        return new ScholarshipModel(id, title, category, program, "Description", openingDate, deadline);
    }

    private static void run(String name, Runnable test) {
        test.run();
        passed++;
        System.out.println("PASS: " + name);
    }

    private static void assertTrue(boolean condition) {
        if (!condition) throw new AssertionError("expected true");
    }

    private static void assertFalse(boolean condition) {
        if (condition) throw new AssertionError("expected false");
    }

    private static void assertEquals(Object expected, Object actual) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError("expected <" + expected + "> but was <" + actual + ">");
        }
    }

    private static final class FakeApplicationRepository extends ScholarshipApplicationRepository {
        private final List<AdminApplicationModel> rows = new ArrayList<>();
        private String savedRegistrationNumber;
        private String savedTrackingId;
        private String savedStatus;
        private String savedFeedback;
        private int feedbackSaves;

        @Override
        public List<AdminApplicationModel> findAllForAdmin() {
            return rows;
        }

        @Override
        public void saveFeedback(String registrationNumber, String trackingId,
                String status, String feedback) {
            feedbackSaves++;
            savedRegistrationNumber = registrationNumber;
            savedTrackingId = trackingId;
            savedStatus = status;
            savedFeedback = feedback;
        }
    }

    private static final class FakeScholarshipRepository extends ScholarshipRepository {
        private final List<ScholarshipModel> saved = new ArrayList<>();

        @Override
        public List<AdminScholarshipModel> findAllForAdmin() {
            return new ArrayList<>();
        }

        @Override
        public void saveForAdmin(ScholarshipModel scholarship) {
            saved.add(scholarship);
        }
    }
}
