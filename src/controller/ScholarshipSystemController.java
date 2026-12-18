package controller;

import model.ScholarshipModel;
import model.ApplicationFeedbackModel;
import model.StudentNotificationModel;
import model.UserModel;

import java.util.List;
import java.util.function.Consumer;

public class ScholarshipSystemController {
    public interface View {
        void showLogin();
        void showDashboard(UserModel user);
        void showScholarshipBrowser(Runnable onBack, Consumer<ScholarshipModel> onApply);
        void showApplication(UserModel user, ScholarshipModel scholarship, Runnable onBack);
        void showNotifications(List<StudentNotificationModel> notifications, Runnable onBack);
        void showFeedback(List<ApplicationFeedbackModel> applications, Runnable onBack);
        void clearTransientScreens();
    }

    private final View view;
    private final StudentActivityController activityController;
    private UserModel activeUser;

    public ScholarshipSystemController(View view) {
        this(view, new StudentActivityController());
    }

    public ScholarshipSystemController(View view, StudentActivityController activityController) {
        this.view = view;
        this.activityController = activityController;
    }

    public void onLoginSuccess(UserModel user) {
        if (user == null) return;
        activeUser = user;
        view.clearTransientScreens();
        view.showDashboard(user);
    }

    public void browseScholarships() {
        if (!isStudent()) return;
        view.showScholarshipBrowser(() -> view.showDashboard(activeUser), this::startApplication);
    }

    public void startApplication(ScholarshipModel scholarship) {
        if (!isStudent() || scholarship == null) return;
        view.showApplication(activeUser, scholarship, this::browseScholarships);
    }

    public void resumeDraft() {
        if (!isStudent()) return;
        view.showApplication(activeUser, null, () -> view.showDashboard(activeUser));
    }

    public void viewNotifications() {
        if (!isStudent()) return;
        view.showNotifications(activityController.getNotifications(activeUser),
                () -> view.showDashboard(activeUser));
    }

    public void viewFeedback() {
        if (!isStudent()) return;
        view.showFeedback(activityController.getFeedback(activeUser),
                () -> view.showDashboard(activeUser));
    }

    public void logout() {
        activeUser = null;
        view.clearTransientScreens();
        view.showLogin();
    }

    private boolean isStudent() {
        return activeUser != null && "Student".equals(activeUser.role);
    }
}