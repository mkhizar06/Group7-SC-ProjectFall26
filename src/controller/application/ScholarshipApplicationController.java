package controller.application;

import controller.home.ScholarshipHomeController;
import javax.swing.SwingUtilities;
import repository.advertisements.JdbcScholarshipAdvertisementRepository;
import repository.advertisements.ScholarshipAdvertisementRepository;

/** Application bootstrap Controller: wires the repository and launches the home-screen flow. */
public final class ScholarshipApplicationController {
    private final ScholarshipAdvertisementRepository advertisementRepository;

    /** Controller setup: creates the JDBC repository used by the application's Model layer. */
    public ScholarshipApplicationController() {
        this(new JdbcScholarshipAdvertisementRepository());
    }

    /** Controller setup: accepts a repository so screens can share one Model data source. */
    public ScholarshipApplicationController(
        ScholarshipAdvertisementRepository advertisementRepository
    ) {
        this.advertisementRepository = advertisementRepository;
    }

    /** Controller entry action: opens the home View with navigation callbacks. */
    public void start() {
        new ScholarshipHomeController(advertisementRepository).show();
    }

    /** Application entry point: starts the MVC flow on Swing's event-dispatch thread. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ScholarshipApplicationController().start());
    }
}
