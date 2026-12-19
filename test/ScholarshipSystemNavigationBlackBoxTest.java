import controller.ScholarshipSystemController;
import controller.StudentActivityController;
import model.ScholarshipModel;
import model.UserModel;
import repository.ScholarshipApplicationDraftRepository;
import repository.ScholarshipApplicationRepository;

import java.util.List;
import java.util.function.Consumer;

public final class ScholarshipSystemNavigationBlackBoxTest {
    private static int passed;

    public static void main(String[] args) {
        run("unauthenticated and admin users cannot open student workflows",
                ScholarshipSystemNavigationBlackBoxTest::blocksNonStudentRoutes);
        run("student routes browse, apply, resume, and return", ScholarshipSystemNavigationBlackBoxTest::routesStudentFlows);
        run("logout clears screens and returns to login", ScholarshipSystemNavigationBlackBoxTest::logsOut);
        System.out.println("Passed " + passed + " student navigation black-box tests.");
    }

    private static void blocksNonStudentRoutes() {
        FakeView view = new FakeView();
        ScholarshipSystemController controller = controller(view);
        controller.browseScholarships();
        controller.resumeDraft();
        assertEquals(0, view.browserShows);
        assertEquals(0, view.applicationShows);

        controller.onLoginSuccess(null);
        assertEquals(0, view.dashboardShows);
        controller.onLoginSuccess(new UserModel("admin@example.edu", "Admin", "Admin", "STAFF-1"));
        controller.browseScholarships();
        assertEquals(1, view.dashboardShows);
        assertEquals(0, view.browserShows);
    }

    private static void routesStudentFlows() {
        FakeView view = new FakeView();
        ScholarshipSystemController controller = controller(view);
        UserModel student = new UserModel("student@example.edu", "Student", "Student", "REG-1");
        ScholarshipModel scholarship = new ScholarshipModel(1, "Need Support", "Need", "BS",
                "Details", "Eligible students", 10000, null, null);
        controller.onLoginSuccess(student);
        assertEquals(1, view.dashboardShows);
        assertEquals(1, view.clearCalls);

        controller.browseScholarships();
        assertEquals(1, view.browserShows);
        view.applyCallback.accept(scholarship);
        assertEquals(1, view.applicationShows);
        assertSame(student, view.lastUser);
        assertSame(scholarship, view.lastScholarship);
        view.applicationBack.run();
        assertEquals(2, view.browserShows);
        view.browserBack.run();
        assertEquals(2, view.dashboardShows);

        controller.resumeDraft();
        assertEquals(2, view.applicationShows);
        assertEquals(null, view.lastScholarship);
        view.applicationBack.run();
        assertEquals(3, view.dashboardShows);
    }

    private static void logsOut() {
        FakeView view = new FakeView();
        ScholarshipSystemController controller = controller(view);
        controller.onLoginSuccess(new UserModel("student@example.edu", "Student", "Student", "REG-1"));
        controller.logout();
        assertEquals(1, view.loginShows);
        assertEquals(2, view.clearCalls);
    }

    private static ScholarshipSystemController controller(FakeView view) {
        return new ScholarshipSystemController(view,
                new StudentActivityController(null, new ScholarshipApplicationDraftRepository() {
                }, new ScholarshipApplicationRepository() {
                }));
    }

    private static void run(String name, Runnable test) {
        test.run();
        passed++;
        System.out.println("PASS: " + name);
    }

    private static void assertEquals(Object expected, Object actual) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError("expected <" + expected + "> but was <" + actual + ">");
        }
    }

    private static void assertSame(Object expected, Object actual) {
        if (expected != actual) throw new AssertionError("expected identical object instance");
    }

    private static final class FakeView implements ScholarshipSystemController.View {
        private int dashboardShows;
        private int browserShows;
        private int applicationShows;
        private int loginShows;
        private int clearCalls;
        private UserModel lastUser;
        private ScholarshipModel lastScholarship;
        private Runnable browserBack;
        private Consumer<ScholarshipModel> applyCallback;
        private Runnable applicationBack;

        @Override
        public void showLogin() {
            loginShows++;
        }

        @Override
        public void showDashboard(UserModel user) {
            dashboardShows++;
            lastUser = user;
        }

        @Override
        public void showScholarshipBrowser(Runnable onBack, Consumer<ScholarshipModel> onApply) {
            browserShows++;
            browserBack = onBack;
            applyCallback = onApply;
        }

        @Override
        public void showApplication(UserModel user, ScholarshipModel scholarship, Runnable onBack) {
            applicationShows++;
            lastUser = user;
            lastScholarship = scholarship;
            applicationBack = onBack;
        }

        @Override
        public void showNotifications(List<model.StudentNotificationModel> notifications, Runnable onBack) {
        }

        @Override
        public void showFeedback(List<model.ApplicationFeedbackModel> applications, Runnable onBack) {
        }

        @Override
        public void clearTransientScreens() {
            clearCalls++;
        }
    }
}
