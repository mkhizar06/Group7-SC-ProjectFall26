import controller.StudentActivityController;
import model.ApplicationFeedbackModel;
import model.ScholarshipApplicationModel;
import model.UserModel;
import repository.ScholarshipApplicationDraftRepository;
import repository.ScholarshipApplicationRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class StudentActivityControllerBlackBoxTest {
    public static void main(String[] args) {
        UserModel student = new UserModel("student@example.edu", "Student", "Student", "REG-1");
        ScholarshipApplicationModel draft = new ScholarshipApplicationModel("Student", "REG-1",
                "student@example.edu", "03001234567", "3.5", "Need", "Need Scholarship",
                "Below PKR 60,000", "", List.of());

        StudentActivityController controller = new StudentActivityController(null,
                new FakeDraftRepository(draft), new FakeApplicationRepository());
        List<ApplicationFeedbackModel> applications = controller.getFeedback(student);

        if (applications.size() != 2) throw new AssertionError("Expected draft and submitted application.");
        ApplicationFeedbackModel savedDraft = applications.get(0);
        if (!"Draft".equals(savedDraft.status)) throw new AssertionError("Draft status was not exposed.");
        if (!draft.scholarshipTitle.equals(savedDraft.scholarshipTitle)) {
            throw new AssertionError("Draft scholarship was not preserved.");
        }
        if (savedDraft.submittedAt != null) {
            throw new AssertionError("Draft was assigned a false submission date.");
        }
        if (!"Submitted".equals(applications.get(1).status)) {
            throw new AssertionError("Submitted application was not preserved.");
        }

        System.out.println("Passed student application draft visibility test.");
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
        @Override
        public List<ApplicationFeedbackModel> findByStudent(String registrationNumber) {
            return new ArrayList<>(List.of(new ApplicationFeedbackModel("SCH-1234",
                    "Existing Scholarship", "Merit", LocalDateTime.now(), null,
                    "Submitted", "")));
        }
    }
}