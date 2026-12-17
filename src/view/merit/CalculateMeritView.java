package view.merit;

import model.advertise.ScholarshipAdvertisementModel;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CalculateMeritView extends JFrame {
    private final JComboBox<ScholarshipAdvertisementModel> scholarshipSelector = new JComboBox<>();
    private final JLabel categoryValue = new JLabel("Not selected");
    private final JLabel reviewedApplicationsValue = new JLabel("Not available");
    private final JTextArea descriptionArea = new JTextArea(3, 30);
    private final JTextField scholarshipsCountField = new JTextField(12);
    private final JTextField incomeThresholdField = new JTextField(12);
    private final JTextArea awardedFeedbackArea = new JTextArea(3, 30);
    private final JTextArea rejectedFeedbackArea = new JTextArea(3, 30);
    private final JPanel incomeCriteriaPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    private final JButton calculatePreviewButton = new JButton("Calculate / Preview Results");
    private final JButton confirmResultsButton = new JButton("Confirm Results");
    private final JButton rejectResultsButton = new JButton("Reject Results");
    private final JLabel emptyScholarshipsLabel = new JLabel("", SwingConstants.CENTER);
    private final DefaultTableModel rankedResultsModel = createTableModel(
        "Rank", "Application ID", "Student", "CGPA", "Monthly Family Income", "Proposed Status"
    );
    private final JLabel dataAvailabilityNote = new JLabel(
        "Reviewed application records are not connected yet. Results cannot be calculated or confirmed."
    );
    private final List<ScholarshipAdvertisementModel> eligibleScholarships;

    /** View constructor: displays eligible Model data supplied by the merit controller. */
    public CalculateMeritView(List<ScholarshipAdvertisementModel> eligibleScholarships) {
        this.eligibleScholarships = new ArrayList<>(eligibleScholarships);
        setTitle("Calculate Merit");
        setSize(1150, 760);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel heading = new JLabel("Calculate Merit", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setBorder(BorderFactory.createEmptyBorder(12, 10, 8, 10));

        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(createScholarshipAndCriteriaPanel(), BorderLayout.CENTER);
        topPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        add(topPanel, BorderLayout.NORTH);

        add(createResultsPanel(), BorderLayout.CENTER);
        add(createActionsPanel(), BorderLayout.SOUTH);

        populateScholarships();
        // View event handler: refreshes displayed scholarship details after a selection change.
        scholarshipSelector.addActionListener(e -> updateSelectedScholarship());
        updateSelectedScholarship();
        setVisible(true);
    }

    /** View helper: lays out scholarship details and award-criteria inputs. */
    private JPanel createScholarshipAndCriteriaPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 0));

        JPanel scholarshipPanel = new JPanel(new GridBagLayout());
        scholarshipPanel.setBorder(BorderFactory.createTitledBorder("Scholarship details"));
        GridBagConstraints gbc = createConstraints();
        addField(scholarshipPanel, gbc, 0, "Scholarship:", scholarshipSelector);
        addField(scholarshipPanel, gbc, 1, "Category:", categoryValue);
        addField(scholarshipPanel, gbc, 2, "Reviewed applications:", reviewedApplicationsValue);

        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setText("Select a scholarship to view its description.");
        addField(scholarshipPanel, gbc, 3, "Description:", new JScrollPane(descriptionArea));

        JPanel criteriaPanel = new JPanel(new GridBagLayout());
        criteriaPanel.setBorder(BorderFactory.createTitledBorder("Award criteria"));
        GridBagConstraints criteriaGbc = createConstraints();
        addField(criteriaPanel, criteriaGbc, 0, "Number of scholarships to award:", scholarshipsCountField);

        incomeCriteriaPanel.add(new JLabel("Monthly family income threshold:"));
        incomeCriteriaPanel.add(incomeThresholdField);
        criteriaGbc.gridy = 1;
        criteriaGbc.gridx = 0;
        criteriaGbc.gridwidth = 2;
        criteriaGbc.weightx = 1;
        criteriaPanel.add(incomeCriteriaPanel, criteriaGbc);

        calculatePreviewButton.setEnabled(false);
        criteriaGbc.gridy = 2;
        criteriaGbc.gridx = 1;
        criteriaGbc.gridwidth = 1;
        criteriaGbc.anchor = GridBagConstraints.EAST;
        criteriaPanel.add(calculatePreviewButton, criteriaGbc);

        panel.add(scholarshipPanel);
        panel.add(criteriaPanel);
        return panel;
    }

    /** View helper: builds the table and empty-state panel for proposed merit results. */
    private JPanel createResultsPanel() {
        JTable rankedResultsTable = new JTable(rankedResultsModel);
        rankedResultsTable.setRowHeight(26);
        rankedResultsTable.setFillsViewportHeight(true);

        JPanel rankedPanel = new JPanel(new BorderLayout(4, 4));
        rankedPanel.setBorder(BorderFactory.createTitledBorder("Ranked applications"));
        rankedPanel.add(new JLabel(
            "Proposed Awarded / Rejected status; need-based results also include monthly family income."
        ), BorderLayout.NORTH);
        rankedPanel.add(new JScrollPane(rankedResultsTable), BorderLayout.CENTER);

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.add(emptyScholarshipsLabel, BorderLayout.NORTH);
        panel.add(rankedPanel, BorderLayout.CENTER);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 10, 0, 10));
        return panel;
    }

    /** View helper: lays out result actions, feedback fields, and data-availability guidance. */
    private JPanel createActionsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel feedbackPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        feedbackPanel.setBorder(BorderFactory.createTitledBorder(
            "Standard feedback provided by the administrator"
        ));
        feedbackPanel.add(createFeedbackField(
            "Feedback for Awarded / selected applications:",
            awardedFeedbackArea
        ));
        feedbackPanel.add(createFeedbackField(
            "Feedback for Rejected applications:",
            rejectedFeedbackArea
        ));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        confirmResultsButton.setEnabled(false);
        rejectResultsButton.setEnabled(false);
        actions.add(rejectResultsButton);
        actions.add(confirmResultsButton);

        JPanel footer = new JPanel(new BorderLayout(8, 0));
        footer.add(dataAvailabilityNote, BorderLayout.CENTER);
        footer.add(actions, BorderLayout.EAST);
        panel.add(feedbackPanel, BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        return panel;
    }

    /** View helper: creates a labeled feedback area for the administrator. */
    private JPanel createFeedbackField(String label, JTextArea feedbackArea) {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.add(new JLabel(label), BorderLayout.NORTH);
        feedbackArea.setLineWrap(true);
        feedbackArea.setWrapStyleWord(true);
        panel.add(new JScrollPane(feedbackArea), BorderLayout.CENTER);
        return panel;
    }

    /** View presentation: fills the selector with eligible advertisements supplied by the controller. */
    private void populateScholarships() {
        for (ScholarshipAdvertisementModel advertisement : eligibleScholarships) {
            scholarshipSelector.addItem(advertisement);
        }

        scholarshipSelector.setRenderer(new DefaultListCellRenderer() {
            /** View renderer: shows a scholarship's title instead of its Model object reference. */
            @Override
            public Component getListCellRendererComponent(
                JList<?> list,
                Object value,
                int index,
                boolean isSelected,
                boolean cellHasFocus
            ) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof ScholarshipAdvertisementModel) {
                    setText(((ScholarshipAdvertisementModel) value).getTitle());
                }
                return this;
            }
        });

        boolean hasEligibleScholarships = !eligibleScholarships.isEmpty();
        scholarshipSelector.setEnabled(hasEligibleScholarships);
        scholarshipsCountField.setEnabled(hasEligibleScholarships);
        emptyScholarshipsLabel.setText(hasEligibleScholarships
            ? ""
            : "No published scholarships with a passed application deadline are available.");
        if (!hasEligibleScholarships) {
            calculatePreviewButton.setEnabled(false);
        }
    }

    /** View presentation: updates scholarship details and enables criteria for the selected category. */
    private void updateSelectedScholarship() {
        ScholarshipAdvertisementModel selected =
            (ScholarshipAdvertisementModel) scholarshipSelector.getSelectedItem();
        if (selected == null) {
            categoryValue.setText("Not selected");
            reviewedApplicationsValue.setText("Not available");
            descriptionArea.setText("Select a scholarship to view its description.");
            incomeCriteriaPanel.setVisible(false);
            incomeThresholdField.setEnabled(false);
            return;
        }

        categoryValue.setText(selected.getCategory());
        reviewedApplicationsValue.setText("Unavailable until application data is integrated");
        descriptionArea.setText(selected.getDescription());
        descriptionArea.setCaretPosition(0);
        incomeCriteriaPanel.setVisible("Need-Based".equals(selected.getCategory()));
        incomeThresholdField.setEnabled("Need-Based".equals(selected.getCategory()));
        scholarshipsCountField.setEnabled(true);
        incomeCriteriaPanel.revalidate();
        incomeCriteriaPanel.repaint();
    }

    /** View helper: creates a read-only table model for merit results. */
    private static DefaultTableModel createTableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            /** View table rule: prevents editing calculated result rows. */
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /** View helper: creates consistent layout constraints for the merit form. */
    private static GridBagConstraints createConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        return gbc;
    }

    /** View helper: adds a labeled component to a form row. */
    private void addField(
        JPanel panel,
        GridBagConstraints gbc,
        int row,
        String label,
        Component field
    ) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.gridwidth = 1;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }
}
