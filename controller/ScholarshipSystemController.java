package controller;

import model.Scholarship;
import model.User;

import java.util.function.Consumer;

public class ScholarshipSystemController {
    public interface View {
        void showLogin();
        void showDashboard(User user);
        void showScholarshipBrowser(Runnable onBack, Consumer<Scholarship> onApply);
        void showApplication(User user, Scholarship scholarship, Runnable onBack);
        void clearTransientScreens();
    }

    private final View view;
    private User activeUser;

    public ScholarshipSystemController(View view) {
        this.view = view;
    }

    public void onLoginSuccess(User user) {
        if (user == null) return;
        activeUser = user;
        view.clearTransientScreens();
        view.showDashboard(user);
    }

    public void browseScholarships() {
        if (!isStudent()) return;
        view.showScholarshipBrowser(() -> view.showDashboard(activeUser), this::startApplication);
    }

    public void startApplication(Scholarship scholarship) {
        if (!isStudent()) return;
        Runnable onBack = scholarship == null
                ? () -> view.showDashboard(activeUser)
                : this::browseScholarships;
        view.showApplication(activeUser, scholarship, onBack);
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