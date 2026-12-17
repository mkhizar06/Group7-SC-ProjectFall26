package view.review;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ReviewApplicationsView extends JFrame {
    private final DefaultTableModel applicationsModel = new DefaultTableModel(
        new String[]{"Application ID", "Student", "Scholarship", "Status"},
        0
    ) {
        /** View table rule: keeps application rows read-only until review data is integrated. */
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JLabel applicationIdValue = new JLabel("Not selected");
    private final JLabel trackingIdValue = new JLabel("Not selected");
    private final JLabel statusValue = new JLabel("Not selected");
    private final JLabel studentNameValue = new JLabel("Not selected");
    private final JLabel scholarshipValue = new JLabel("Not selected");
    private final JLabel registrationNoValue = new JLabel("Not selected");
    private final JLabel departmentValue = new JLabel("Not selected");
    private final JLabel semesterValue = new JLabel("Not selected");
    private final JLabel scholarshipHolderValue = new JLabel("Not selected");
    private final JLabel fatherNameValue = new JLabel("Not selected");
    private final JLabel contactValue = new JLabel("Not selected");
    private final JLabel addressValue = new JLabel("Not selected");
    private final JLabel cnicValue = new JLabel("Not selected");
    private final JTextArea earlierFeedback = new JTextArea(3, 30);
    private final DefaultListModel<String> documentsModel = new DefaultListModel<>();
    private final JList<String> documentsList = new JList<>(documentsModel);
    private final JTextArea documentPreview = new JTextArea();
    private final JComboBox<String> reviewOutcome = new JComboBox<>(new String[]{
        "Select status...", "Reviewed", "Rejected"
    });
    private final JTextArea reviewFeedback = new JTextArea(3, 30);
    private final JButton submitReviewButton = new JButton("Submit Review");

    /** View constructor: builds the review screen while application data integration is pending. */
    public ReviewApplicationsView() {
        setTitle("Review Submitted Applications");
        setSize(1200, 760);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel heading = new JLabel("Review Submitted Applications", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setBorder(BorderFactory.createEmptyBorder(12, 10, 8, 10));
        add(heading, BorderLayout.NORTH);

        JSplitPane mainSplitPane = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT,
            createApplicationsPanel(),
            createApplicationDetailsPanel()
        );
        mainSplitPane.setResizeWeight(0.38);
        mainSplitPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        add(mainSplitPane, BorderLayout.CENTER);

        setVisible(true);
    }

    /** View helper: creates the applications list, search controls, and empty-state message. */
    private JPanel createApplicationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Submitted applications"));

        JPanel filters = new JPanel(new GridLayout(0, 1, 4, 4));
        filters.add(new JLabel("Filter by application ID or student name:"));
        JTextField searchField = new JTextField();
        searchField.setEnabled(false);
        filters.add(searchField);
        filters.add(new JLabel(
            "Application data is not connected yet. Status updates, feedback, and notifications are unavailable."
        ));
        panel.add(filters, BorderLayout.NORTH);

        JTable applicationsTable = new JTable(applicationsModel);
        applicationsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        applicationsTable.setRowHeight(26);
        applicationsTable.setFillsViewportHeight(true);

        JLabel emptyState = new JLabel(
            "No submitted applications are available yet.",
            SwingConstants.CENTER
        );
        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.add(emptyState, BorderLayout.NORTH);
        listPanel.add(new JScrollPane(applicationsTable), BorderLayout.CENTER);
        panel.add(listPanel, BorderLayout.CENTER);
        return panel;
    }

    /** View helper: lays out applicant details, attachments, previews, and review controls. */
    private JPanel createApplicationDetailsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Application details"));

        JPanel details = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 6, 3, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 0;

        int row = 0;
        row = addSection(details, gbc, row, "Application");
        row = addDetail(details, gbc, row, "Application ID:", applicationIdValue);
        row = addDetail(details, gbc, row, "Tracking ID:", trackingIdValue);
        row = addDetail(details, gbc, row, "Scholarship:", scholarshipValue);
        row = addDetail(details, gbc, row, "Current status:", statusValue);
        row = addSection(details, gbc, row, "Student");
        row = addDetail(details, gbc, row, "Name:", studentNameValue);
        row = addDetail(details, gbc, row, "Registration number:", registrationNoValue);
        row = addDetail(details, gbc, row, "Department:", departmentValue);
        row = addDetail(details, gbc, row, "Semester:", semesterValue);
        row = addDetail(details, gbc, row, "Scholarship holder:", scholarshipHolderValue);
        row = addSection(details, gbc, row, "Biographical information");
        row = addDetail(details, gbc, row, "Father name:", fatherNameValue);
        row = addDetail(details, gbc, row, "Contact:", contactValue);
        row = addDetail(details, gbc, row, "Address:", addressValue);
        row = addDetail(details, gbc, row, "CNIC:", cnicValue);
        row = addSection(details, gbc, row, "Earlier feedback");
        earlierFeedback.setEditable(false);
        earlierFeedback.setLineWrap(true);
        earlierFeedback.setWrapStyleWord(true);
        earlierFeedback.setText("No application selected.");
        addWideDetail(details, gbc, row, new JScrollPane(earlierFeedback));

        JScrollPane detailsScrollPane = new JScrollPane(details);
        detailsScrollPane.setBorder(BorderFactory.createTitledBorder("Applicant information"));

        documentsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane documentsScrollPane = new JScrollPane(documentsList);
        documentsScrollPane.setBorder(BorderFactory.createTitledBorder("Attached documents"));
        documentsScrollPane.setPreferredSize(new Dimension(220, 150));

        documentPreview.setEditable(false);
        documentPreview.setLineWrap(true);
        documentPreview.setWrapStyleWord(true);
        documentPreview.setText(
            "Select an attached document to preview it. Document preview will be connected when file storage is available."
        );
        JScrollPane previewScrollPane = new JScrollPane(documentPreview);
        previewScrollPane.setBorder(BorderFactory.createTitledBorder("Document preview"));

        JSplitPane documentsSplitPane = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT,
            documentsScrollPane,
            previewScrollPane
        );
        documentsSplitPane.setResizeWeight(0.35);

        JPanel reviewPanel = createReviewPanel();
        JSplitPane rightSplitPane = new JSplitPane(
            JSplitPane.VERTICAL_SPLIT,
            detailsScrollPane,
            documentsSplitPane
        );
        rightSplitPane.setResizeWeight(0.55);

        panel.add(rightSplitPane, BorderLayout.CENTER);
        panel.add(reviewPanel, BorderLayout.SOUTH);
        return panel;
    }

    /** View helper: builds the disabled review form that will receive controller actions later. */
    private JPanel createReviewPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Submit review"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        panel.add(new JLabel("Final status (required):"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        reviewOutcome.setEnabled(false);
        panel.add(reviewOutcome, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        panel.add(new JLabel("Feedback for student (required):"), gbc);
        reviewFeedback.setLineWrap(true);
        reviewFeedback.setWrapStyleWord(true);
        reviewFeedback.setEnabled(false);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(new JScrollPane(reviewFeedback), gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        submitReviewButton.setEnabled(false);
        panel.add(submitReviewButton, gbc);
        return panel;
    }

    /** View helper: inserts a section heading into the applicant-details grid. */
    private int addSection(JPanel panel, GridBagConstraints gbc, int row, String title) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        JLabel sectionLabel = new JLabel(title);
        sectionLabel.setFont(sectionLabel.getFont().deriveFont(Font.BOLD));
        panel.add(sectionLabel, gbc);
        gbc.gridwidth = 1;
        return row + 1;
    }

    /** View helper: adds a wide component spanning both columns of the details grid. */
    private void addWideDetail(JPanel panel, GridBagConstraints gbc, int row, Component component) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        panel.add(component, gbc);
        gbc.gridwidth = 1;
    }

    /** View helper: adds a labeled value row to the applicant-details grid. */
    private int addDetail(JPanel panel, GridBagConstraints gbc, int row, String label, JLabel value) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(value, gbc);
        return row + 1;
    }
}
