package view;

import Theme.Theme;
import controller.AdminManagementController;
import model.AdminApplicationModel;
import model.AdminScholarshipModel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class AdminMeritCalculationView extends JPanel {
    private static final class ScholarshipItem {
        final AdminScholarshipModel model;

        ScholarshipItem(AdminScholarshipModel model) {
            this.model = model;
        }

        @Override
        public String toString() {
            return model.scholarship.title + " (" + model.scholarship.category + ")";
        }
    }

    private static final class RankedResult {
        final AdminApplicationModel application;
        final String proposedStatus;

        RankedResult(AdminApplicationModel application, String proposedStatus) {
            this.application = application;
            this.proposedStatus = proposedStatus;
        }
    }

    private final AdminManagementController controller;
    private final JComboBox<ScholarshipItem> scholarshipSelector = new JComboBox<>();
    private final JLabel categoryValue = new JLabel("Not selected");
    private final JLabel shortlistedCountValue = new JLabel("0");
    private final JTextArea descriptionArea = new JTextArea(3, 30);
    private final JTextField scholarshipsCountField = new JTextField(12);
    private final JTextField incomeThresholdField = new JTextField(12);
    private final JPanel incomeCriteriaPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    private final JButton calculatePreviewButton = new JButton("Calculate / Preview Results");
    private final JButton confirmResultsButton = new JButton("Confirm Results");
    private final JButton rejectResultsButton = new JButton("Reject Results");
    private final JTextArea awardedFeedbackArea = new JTextArea(3, 30);
    private final JTextArea rejectedFeedbackArea = new JTextArea(3, 30);
    private final JLabel statusMessage = new JLabel(" ");
    private final DefaultTableModel rankedResultsModel = new DefaultTableModel(
            new String[]{"Rank", "Tracking ID", "Student", "CGPA", "Monthly Family Income", "Proposed Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable rankedTable = new JTable(rankedResultsModel);

    private List<AdminApplicationModel> allApplications = new ArrayList<>();
    private List<AdminApplicationModel> currentShortlisted = new ArrayList<>();
    private List<RankedResult> previewResults = new ArrayList<>();

    public AdminMeritCalculationView(AdminManagementController controller) {
        this(controller, null);
    }

    public AdminMeritCalculationView(AdminManagementController controller, String initialScholarshipTitle) {
        this.controller = controller;
        Theme.install();
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));

        add(createPageHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);
        add(createActionsPanel(), BorderLayout.SOUTH);

        scholarshipSelector.addActionListener(e -> updateSelectedScholarship());
        calculatePreviewButton.addActionListener(e -> calculatePreview());
        rejectResultsButton.addActionListener(e -> clearPreview("Preview cleared."));
        confirmResultsButton.addActionListener(e -> confirmResults());

        loadData(initialScholarshipTitle);
    }

    private JPanel createPageHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(Theme.BACKGROUND);
        JLabel title = new JLabel("Calculate Merit");
        Theme.stylePageTitle(title);
        JLabel subtitle = new JLabel("Rank shortlisted applications, preview awards, and publish final decisions.");
        Theme.styleMutedLabel(subtitle);
        header.add(title);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitle);
        return header;
    }

    private JPanel createMainContent() {
        JPanel main = new JPanel(new BorderLayout(0, 12));
        main.setBackground(Theme.BACKGROUND);
        main.add(createScholarshipAndCriteriaPanel(), BorderLayout.NORTH);
        main.add(createResultsPanel(), BorderLayout.CENTER);
        return main;
    }

    private JPanel createScholarshipAndCriteriaPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 12, 0));
        panel.setBackground(Theme.BACKGROUND);

        JPanel scholarshipPanel = new JPanel(new GridBagLayout());
        scholarshipPanel.setBackground(Theme.WHITE);
        scholarshipPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Scholarship details"),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        GridBagConstraints gbc = createConstraints();
        Theme.styleInput(scholarshipSelector);
        addField(scholarshipPanel, gbc, 0, "Scholarship:", scholarshipSelector);
        addField(scholarshipPanel, gbc, 1, "Category:", categoryValue);
        addField(scholarshipPanel, gbc, 2, "Shortlisted applications:", shortlistedCountValue);

        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setFont(Theme.NORMAL);
        addField(scholarshipPanel, gbc, 3, "Description:", new JScrollPane(descriptionArea));

        JPanel criteriaPanel = new JPanel(new GridBagLayout());
        criteriaPanel.setBackground(Theme.WHITE);
        criteriaPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Award criteria"),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        GridBagConstraints criteriaGbc = createConstraints();
        Theme.styleInput(scholarshipsCountField);
        Theme.styleInput(incomeThresholdField);
        addField(criteriaPanel, criteriaGbc, 0, "Number of scholarships to award:", scholarshipsCountField);

        incomeCriteriaPanel.setBackground(Theme.WHITE);
        incomeCriteriaPanel.add(new JLabel("Monthly family income threshold:"));
        incomeCriteriaPanel.add(incomeThresholdField);
        criteriaGbc.gridy = 1;
        criteriaGbc.gridx = 0;
        criteriaGbc.gridwidth = 2;
        criteriaGbc.weightx = 1;
        criteriaPanel.add(incomeCriteriaPanel, criteriaGbc);

        Theme.styleButton(calculatePreviewButton);
        criteriaGbc.gridy = 2;
        criteriaGbc.gridx = 1;
        criteriaGbc.gridwidth = 1;
        criteriaGbc.anchor = GridBagConstraints.EAST;
        criteriaPanel.add(calculatePreviewButton, criteriaGbc);

        panel.add(scholarshipPanel);
        panel.add(criteriaPanel);
        return panel;
    }

    private JPanel createResultsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Theme.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Ranked applications"),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));

        JLabel info = new JLabel("Proposed Approved / Rejected status based on CGPA and criteria.");
        Theme.styleMutedLabel(info);
        panel.add(info, BorderLayout.NORTH);

        Theme.styleTable(rankedTable);
        JScrollPane scroll = new JScrollPane(rankedTable);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        panel.add(scroll, BorderLayout.CENTER);

        JPanel feedbackPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        feedbackPanel.setBackground(Theme.WHITE);
        feedbackPanel.setBorder(BorderFactory.createTitledBorder("Standard feedback provided by the administrator"));
        feedbackPanel.add(createFeedbackBox("Feedback for Awarded / selected applications:", awardedFeedbackArea));
        feedbackPanel.add(createFeedbackBox("Feedback for Rejected applications:", rejectedFeedbackArea));
        panel.add(feedbackPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createFeedbackBox(String label, JTextArea area) {
        JPanel box = new JPanel(new BorderLayout(0, 4));
        box.setBackground(Theme.WHITE);
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.SMALL);
        lbl.setForeground(Theme.TEXT_SECONDARY);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(Theme.NORMAL);
        box.add(lbl, BorderLayout.NORTH);
        box.add(new JScrollPane(area), BorderLayout.CENTER);
        return box;
    }

    private JPanel createActionsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(Theme.BACKGROUND);
        statusMessage.setFont(Theme.NORMAL);
        statusMessage.setHorizontalAlignment(SwingConstants.LEFT);
        panel.add(statusMessage, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setBackground(Theme.BACKGROUND);
        Theme.styleQuietButton(rejectResultsButton);
        Theme.styleButton(confirmResultsButton);
        rejectResultsButton.setEnabled(false);
        confirmResultsButton.setEnabled(false);
        buttons.add(rejectResultsButton);
        buttons.add(confirmResultsButton);
        panel.add(buttons, BorderLayout.EAST);
        return panel;
    }

    private void loadData(String initialScholarshipTitle) {
        scholarshipSelector.removeAllItems();
        try {
            List<AdminScholarshipModel> scholarships = controller.getScholarships();
            allApplications = controller.getApplications();
            int selectedIndex = 0;
            for (int i = 0; i < scholarships.size(); i++) {
                AdminScholarshipModel item = scholarships.get(i);
                scholarshipSelector.addItem(new ScholarshipItem(item));
                if (initialScholarshipTitle != null
                        && initialScholarshipTitle.equalsIgnoreCase(item.scholarship.title)) {
                    selectedIndex = i;
                }
            }
            if (scholarshipSelector.getItemCount() > 0) {
                scholarshipSelector.setSelectedIndex(selectedIndex);
            }
            updateSelectedScholarship();
        } catch (IllegalStateException ex) {
            statusMessage.setForeground(Theme.ERROR);
            statusMessage.setText(ex.getMessage());
            calculatePreviewButton.setEnabled(false);
        }
    }

    private void updateSelectedScholarship() {
        ScholarshipItem item = (ScholarshipItem) scholarshipSelector.getSelectedItem();
        if (item == null) {
            categoryValue.setText("Not selected");
            shortlistedCountValue.setText("0");
            descriptionArea.setText("");
            currentShortlisted = new ArrayList<>();
            calculatePreviewButton.setEnabled(false);
            clearPreview("No scholarships available.");
            return;
        }
        AdminScholarshipModel s = item.model;
        categoryValue.setText(s.scholarship.category);
        descriptionArea.setText(s.scholarship.description);
        boolean isNeed = "Need".equalsIgnoreCase(s.scholarship.category);
        incomeCriteriaPanel.setVisible(isNeed);

        currentShortlisted = new ArrayList<>();
        for (AdminApplicationModel app : allApplications) {
            if ("Shortlisted".equalsIgnoreCase(app.status)
                    && s.scholarship.title.equalsIgnoreCase(app.scholarshipTitle)) {
                currentShortlisted.add(app);
            }
        }
        shortlistedCountValue.setText(String.valueOf(currentShortlisted.size()));
        calculatePreviewButton.setEnabled(!currentShortlisted.isEmpty());
        clearPreview(currentShortlisted.isEmpty()
                ? "No shortlisted applications for this scholarship."
                : "Enter award criteria and click Calculate / Preview Results.");
    }

    private void calculatePreview() {
        if (currentShortlisted.isEmpty()) {
            statusMessage.setForeground(Theme.ERROR);
            statusMessage.setText("No shortlisted applications to rank.");
            return;
        }
        int awardsCount;
        try {
            awardsCount = Integer.parseInt(scholarshipsCountField.getText().trim());
            if (awardsCount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            statusMessage.setForeground(Theme.ERROR);
            statusMessage.setText("Enter a valid positive number of scholarships to award.");
            return;
        }

        ScholarshipItem selectedItem = (ScholarshipItem) scholarshipSelector.getSelectedItem();
        boolean isNeed = selectedItem != null && "Need".equalsIgnoreCase(selectedItem.model.scholarship.category);
        Double incomeThreshold = null;
        if (isNeed && !incomeThresholdField.getText().trim().isEmpty()) {
            try {
                incomeThreshold = Double.parseDouble(incomeThresholdField.getText().trim());
                if (incomeThreshold < 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                statusMessage.setForeground(Theme.ERROR);
                statusMessage.setText("Enter a valid non-negative monthly family income threshold.");
                return;
            }
        }

        List<AdminApplicationModel> sorted = new ArrayList<>(currentShortlisted);
        sorted.sort(Comparator.comparingDouble((AdminApplicationModel a) -> parseDoubleSafe(a.cgpa, 0.0)).reversed()
                .thenComparingDouble(a -> parseIncomeSafe(a.incomeRange)));

        previewResults = new ArrayList<>();
        rankedResultsModel.setRowCount(0);
        int awardedSoFar = 0;
        for (int i = 0; i < sorted.size(); i++) {
            AdminApplicationModel app = sorted.get(i);
            boolean incomeOk = true;
            if (isNeed && incomeThreshold != null) {
                double income = parseIncomeSafe(app.incomeRange);
                incomeOk = income <= incomeThreshold;
            }
            String proposed;
            if (incomeOk && awardedSoFar < awardsCount) {
                proposed = "Approved";
                awardedSoFar++;
            } else {
                proposed = "Rejected";
            }
            previewResults.add(new RankedResult(app, proposed));
            rankedResultsModel.addRow(new Object[]{
                    i + 1,
                    app.trackingId,
                    app.applicantName,
                    app.cgpa,
                    app.incomeRange.isEmpty() ? "N/A" : app.incomeRange,
                    proposed
            });
        }

        confirmResultsButton.setEnabled(!previewResults.isEmpty());
        rejectResultsButton.setEnabled(!previewResults.isEmpty());
        statusMessage.setForeground(Theme.TEXT_SECONDARY);
        statusMessage.setText("Preview generated. Review and click Confirm Results to publish.");
    }

    private void confirmResults() {
        if (previewResults.isEmpty()) return;
        String awardedFeedback = awardedFeedbackArea.getText().trim();
        String rejectedFeedback = rejectedFeedbackArea.getText().trim();
        try {
            for (RankedResult result : previewResults) {
                String fb = "Approved".equals(result.proposedStatus) ? awardedFeedback : rejectedFeedback;
                controller.saveDecision(result.application, result.proposedStatus, fb);
            }
            statusMessage.setForeground(Theme.SUCCESS);
            statusMessage.setText("Merit results confirmed and published to students.");
            String currentTitle = ((ScholarshipItem) scholarshipSelector.getSelectedItem()).model.scholarship.title;
            loadData(currentTitle);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            statusMessage.setForeground(Theme.ERROR);
            statusMessage.setText(ex.getMessage());
        }
    }

    private void clearPreview(String msg) {
        previewResults = new ArrayList<>();
        rankedResultsModel.setRowCount(0);
        confirmResultsButton.setEnabled(false);
        rejectResultsButton.setEnabled(false);
        statusMessage.setForeground(Theme.MUTED);
        statusMessage.setText(msg);
    }

    private static double parseDoubleSafe(String value, double fallback) {
        if (value == null || value.trim().isEmpty()) return fallback;
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private static double parseIncomeSafe(String incomeRange) {
        if (incomeRange == null || incomeRange.trim().isEmpty()) return Double.MAX_VALUE;
        String digits = incomeRange.replaceAll("[^0-9.]", "");
        if (digits.isEmpty()) return Double.MAX_VALUE;
        try {
            return Double.parseDouble(digits);
        } catch (NumberFormatException ex) {
            return Double.MAX_VALUE;
        }
    }

    private static GridBagConstraints createConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    private static void addField(JPanel panel, GridBagConstraints gbc, int row, String label, Component control) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.SMALL);
        lbl.setForeground(Theme.TEXT_SECONDARY);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(control, gbc);
    }
}
