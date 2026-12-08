package ViewScholarshipAds;

import ApplyForScholarshipScreen.ApplyForScholarship;
import Source.ScreenLauncher;

import java.awt.CardLayout;
import javax.swing.JPanel;

/**
 * Navigation controller for the "View Scholarship Advertisements" screen.
 *
 * ScreenLauncher owns the actual window, so this class does not extend JFrame.
 * It decides WHAT is shown and HOW this screen moves to other screens:
 *   - createViewAdsPanel() : hosts the ads and application screens in one card layout
 *   - openViewAds()        : opens the standalone advertisements workflow
 */
public class MainFrame {

    /** Window title used whenever this screen is launched. */
    public static final String TITLE = "View Scholarship Advertisements";

    /** Builds the screen. Back is null because the screen runs standalone. */
    public static JPanel createViewAdsPanel() {
        JPanel cards = new JPanel(new CardLayout());
        CardLayout layout = (CardLayout) cards.getLayout();
        ApplyForScholarship[] applicationCard = new ApplyForScholarship[1];
        ViewScholarshipAds adsPanel = new ViewScholarshipAds(
            () -> layout.show(cards, "ads"),
                    scholarship -> {
                if (applicationCard[0] != null) cards.remove(applicationCard[0]);
                ApplyForScholarship applyPanel = new ApplyForScholarship(
                    null,
                    null,
                    scholarship.category,
                    scholarship.title,
                    () -> layout.show(cards, "ads"));
                    applicationCard[0] = applyPanel;
                cards.add(applyPanel, "application");
                layout.show(cards, "application");
            });
        cards.add(adsPanel, "ads");
        layout.show(cards, "ads");
        return cards;
    }

    /** Opens this screen in its own window (call from Login/Dashboard). */
    public static void openViewAds() {
        ScreenLauncher.show(TITLE, createViewAdsPanel());
    }
}
