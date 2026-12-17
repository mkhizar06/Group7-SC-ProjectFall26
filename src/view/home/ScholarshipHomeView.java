package view.home;

import javax.swing.*;
import java.awt.*;

// Starting screen for the scholarship advertisement workflow.
public class ScholarshipHomeView extends JFrame {
    public interface NavigationListener {
        /** View-to-Controller event: request the advertise scholarship screen. */
        void onAdvertiseScholarship();

        /** View-to-Controller event: request the list of available scholarships. */
        void onViewAvailableScholarships();

        /** View-to-Controller event: request the list of previous scholarships. */
        void onViewPreviousScholarships();

        /** View-to-Controller event: request the scholarship management screen. */
        void onManageScholarships();

        /** View-to-Controller event: request the submitted application review screen. */
        void onReviewApplications();

        /** View-to-Controller event: request merit calculation. */
        void onCalculateMerit();
    }

    /** View constructor: builds the home screen and sends button events to the controller listener. */
    public ScholarshipHomeView(NavigationListener listener) {
        setTitle("Scholarship Management");
        setSize(600, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());

        JPanel actionsPanel = new JPanel(new GridLayout(0, 1, 12, 12));
        actionsPanel.setBorder(BorderFactory.createEmptyBorder(24, 40, 24, 40));

        // View event handlers: forward each home-screen choice to its Controller navigation callback.
        JButton advertiseButton = new JButton("Advertise Scholarship");
        advertiseButton.addActionListener(e -> listener.onAdvertiseScholarship());
        actionsPanel.add(advertiseButton);

        JButton viewAdvertisementsButton = new JButton("View Available Scholarships");
        viewAdvertisementsButton.addActionListener(e -> listener.onViewAvailableScholarships());
        actionsPanel.add(viewAdvertisementsButton);

        JButton viewPreviousAdvertisementsButton = new JButton("View Previous Scholarships");
        viewPreviousAdvertisementsButton.addActionListener(e -> listener.onViewPreviousScholarships());
        actionsPanel.add(viewPreviousAdvertisementsButton);

        JButton manageAdvertisementsButton = new JButton("Manage Scholarship Ads");
        manageAdvertisementsButton.addActionListener(e -> listener.onManageScholarships());
        actionsPanel.add(manageAdvertisementsButton);

        JButton reviewApplicationsButton = new JButton("Review Submitted Applications");
        reviewApplicationsButton.addActionListener(e -> listener.onReviewApplications());
        actionsPanel.add(reviewApplicationsButton);

        JButton calculateMeritButton = new JButton("Calculate Merit");
        calculateMeritButton.addActionListener(e -> listener.onCalculateMerit());
        actionsPanel.add(calculateMeritButton);

        add(actionsPanel);
        setVisible(true);
    }
}
