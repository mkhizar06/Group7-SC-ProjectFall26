import controller.ApplicationController;
import model.ApplicationFeedbackModel;
import model.ScholarshipApplicationModel;
import model.SubmittedDocument;
import repository.EmailDomainRepository;
import repository.ApplicationDocumentStorage;
import repository.ScholarshipApplicationDraftRepository;
import repository.ScholarshipApplicationRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public final class StudentApplicationBlackBoxTest {
    private static int passed;

    public static void main(String[] args) {
        run("email, phone, and CGPA rules", StudentApplicationBlackBoxTest::validatesApplicationInputs);
        run("application email domain lookup", StudentApplicationBlackBoxTest::checksEmailDomain);
        run("uploaded documents are copied for reviewer access",
            StudentApplicationBlackBoxTest::storesUploadedDocument);
        run("draft save, load, and delete", StudentApplicationBlackBoxTest::managesDraftLifecycle);
        run("submission returns tracking ID and persists details",
                StudentApplicationBlackBoxTest::submitsApplication);
        run("submission feedback is delegated", StudentApplicationBlackBoxTest::delegatesFeedback);
        System.out.println("Passed " + passed + " student application black-box tests.");
    }

    private static void validatesApplicationInputs() {
        assertTrue(ApplicationController.isValidEmailSyntax("student@example.edu"));
        assertFalse(ApplicationController.isValidEmailSyntax("student@@example.edu"));
        assertTrue(ApplicationController.isValidPhone("0300 1234567"));
        assertTrue(ApplicationController.isValidPhone("+923001234567"));
        assertFalse(ApplicationController.isValidPhone("12345"));
        assertTrue(ApplicationController.isValidCgpa("4.0"));
        assertFalse(ApplicationController.isValidCgpa("4.1"));
        assertFalse(ApplicationController.isValidCgpa("NaN"));
    }

    private static void checksEmailDomain() {
        FakeEmailDomainRepository domains = new FakeEmailDomainRepository();
        ApplicationController controller = new ApplicationController(domains,
                new FakeDraftRepository(), new FakeApplicationRepository());
        assertTrue(controller.emailDomainExists("example.edu"));
        assertFalse(controller.emailDomainExists("missing.invalid"));
        assertEquals(2, domains.lookups);
    }

    private static void storesUploadedDocument() {
        String previousUploadDirectory = System.getProperty("APP_UPLOAD_DIR");
        Path testDirectory = null;
        try {
            testDirectory = Files.createTempDirectory("scholarship-document-test");
            Path uploadDirectory = testDirectory.resolve("uploads");
            Path source = testDirectory.resolve("transcript.pdf");
            byte[] contents = "sample attachment".getBytes(StandardCharsets.UTF_8);
            Files.write(source, contents);
            System.setProperty("APP_UPLOAD_DIR", uploadDirectory.toString());

            SubmittedDocument document = ApplicationDocumentStorage.store(source.toFile(), "REG-42");
            Path storedFile = Paths.get(document.storedPath);
            assertEquals("transcript.pdf", document.name);
            assertTrue(Files.isRegularFile(storedFile));
            assertTrue(java.util.Arrays.equals(contents, Files.readAllBytes(storedFile)));
        } catch (IOException exception) {
            throw new AssertionError("Could not test uploaded document storage.", exception);
        } finally {
            if (previousUploadDirectory == null) {
                System.clearProperty("APP_UPLOAD_DIR");
            } else {
                System.setProperty("APP_UPLOAD_DIR", previousUploadDirectory);
            }
            if (testDirectory != null) deleteTestDirectory(testDirectory);
        }
    }

    private static void deleteTestDirectory(Path directory) {
        try (java.util.stream.Stream<Path> paths = Files.walk(directory)) {
            for (Path path : paths.sorted(java.util.Comparator.reverseOrder()).toArray(Path[]::new)) {
                Files.deleteIfExists(path);
            }
        } catch (IOException exception) {
            throw new AssertionError("Could not clean up uploaded document test files.", exception);
        }
    }

    private static void managesDraftLifecycle() {
        FakeDraftRepository drafts = new FakeDraftRepository();
        ApplicationController controller = new ApplicationController(new FakeEmailDomainRepository(),
                drafts, new FakeApplicationRepository());
        ScholarshipApplicationModel draft = application();

        controller.saveDraft(draft);
        assertSame(draft, controller.loadDraft("REG-42"));
        assertEquals(null, controller.loadDraft(" "));
        controller.deleteDraft("REG-42");
        assertEquals(null, controller.loadDraft("REG-42"));
        controller.deleteDraft(" ");
        assertEquals(1, drafts.deletes);
    }

    private static void submitsApplication() {
        FakeApplicationRepository submissions = new FakeApplicationRepository();
        ApplicationController controller = new ApplicationController(new FakeEmailDomainRepository(),
                new FakeDraftRepository(), submissions);
        ScholarshipApplicationModel application = application();

        String trackingId = controller.submit(application);
        assertTrue(Pattern.matches("SCH-[0-9]{4}", trackingId));
        assertEquals("REG-42", submissions.registrationNumber);
        assertSame(application, submissions.savedApplication);
        assertEquals(trackingId, submissions.trackingId);
    }

    private static void delegatesFeedback() {
        FakeApplicationRepository submissions = new FakeApplicationRepository();
        ApplicationController controller = new ApplicationController(new FakeEmailDomainRepository(),
                new FakeDraftRepository(), submissions);
        controller.saveFeedback("REG-42", "SCH-1234", "Approved", "  Good work  ");
        assertEquals("REG-42", submissions.feedbackRegistrationNumber);
        assertEquals("SCH-1234", submissions.feedbackTrackingId);
        assertEquals("Approved", submissions.feedbackStatus);
        assertEquals("  Good work  ", submissions.feedback);

        List<ApplicationFeedbackModel> expected = List.of(new ApplicationFeedbackModel(
                "SCH-1234", "Need Scholarship", "Need", LocalDateTime.now(), null,
                "Approved", "Good work"));
        submissions.feedbackRows = expected;
        assertSame(expected, controller.getSubmissions("REG-42"));
    }

    private static ScholarshipApplicationModel application() {
        return new ScholarshipApplicationModel("Test Student", "REG-42", "student@example.edu",
                "03001234567", "3.5", "Need", "Need Scholarship", "Below PKR 60,000",
                "My statement", List.of(new SubmittedDocument("transcript.pdf", "")));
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

    private static void assertSame(Object expected, Object actual) {
        if (expected != actual) throw new AssertionError("expected identical object instance");
    }

    private static final class FakeEmailDomainRepository extends EmailDomainRepository {
        private int lookups;

        @Override
        public boolean exists(String domain) {
            lookups++;
            return "example.edu".equals(domain);
        }
    }

    private static final class FakeDraftRepository extends ScholarshipApplicationDraftRepository {
        private final Map<String, ScholarshipApplicationModel> saved = new HashMap<>();
        private int deletes;

        @Override
        public void save(ScholarshipApplicationModel application) {
            saved.put(application.registrationNumber, application);
        }

        @Override
        public ScholarshipApplicationModel load(String registrationNumber) {
            return saved.get(registrationNumber);
        }

        @Override
        public void delete(String registrationNumber) {
            deletes++;
            saved.remove(registrationNumber);
        }
    }

    private static final class FakeApplicationRepository extends ScholarshipApplicationRepository {
        private String registrationNumber;
        private ScholarshipApplicationModel savedApplication;
        private String trackingId;
        private String feedbackRegistrationNumber;
        private String feedbackTrackingId;
        private String feedbackStatus;
        private String feedback;
        private List<ApplicationFeedbackModel> feedbackRows = new ArrayList<>();

        @Override
        public void saveSubmission(String registrationNumber, ScholarshipApplicationModel application,
                String trackingId) {
            this.registrationNumber = registrationNumber;
            savedApplication = application;
            this.trackingId = trackingId;
        }

        @Override
        public List<ApplicationFeedbackModel> findByStudent(String registrationNumber) {
            this.registrationNumber = registrationNumber;
            return feedbackRows;
        }

        @Override
        public void saveFeedback(String registrationNumber, String trackingId,
                String status, String feedback) {
            feedbackRegistrationNumber = registrationNumber;
            feedbackTrackingId = trackingId;
            feedbackStatus = status;
            this.feedback = feedback;
        }
    }
}
