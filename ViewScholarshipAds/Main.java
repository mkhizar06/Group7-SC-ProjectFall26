package ViewScholarshipAds;

import Source.ScreenLauncher;

/**
 * Entry point of the "View Scholarship Advertisements" screen.
 * Runs the screen standalone through the shared ScreenLauncher.
 *
 * Run this class to test the screen on its own.
 */
public class Main {

    public static void main(String[] args) {
        // MainFrame builds the screen and wires its navigation callbacks;
        // ScreenLauncher creates the window and displays it.
        ScreenLauncher.show(MainFrame.TITLE, MainFrame.createViewAdsPanel());
    }
}
