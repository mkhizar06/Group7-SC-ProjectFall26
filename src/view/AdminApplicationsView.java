package view;

import Theme.Theme;
import controller.AdminManagementController;
import model.AdminApplicationModel;
import model.SubmittedDocument;
import repository.ApplicationDocumentStorage;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class AdminApplicationsView extends JPanel {
    private static final String[] STATUSES = {
        "All", "Submitted", "Under Review", "Shortlisted", "Approved", "Rejected"
    };

    private final AdminManagementController controller;
    private final Consumer<String> onShortlisted;
    private final JComboBox<String> statusFilter = new JComboBox<>(STATUSES);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Submitted", "Applicant", "Scholarship", "CGPA", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JLabel detailHeading = new JLabel("Select an application to review.");
    private final JLabel applicantSummary = new JLabel(" ");
    private final JLabel contactSummary = new JLabel(" ");
    private final JLabel academicSummary = new JLabel(" ");
    private final JTextArea statement = new JTextArea();
    private final JScrollPane statementScroll = new JScrollPane(statement);
    private final JPanel narrative = new JPanel(new BorderLayout(0, 8));
    private final DefaultListModel<SubmittedDocument> documentsModel = new DefaultListModel<>();
    private final JList<SubmittedDocument> documentsList = new JList<>(documentsModel);
    private final JButton openAttachmentButton = new JButton("Open selected file");
    private final JComboBox<String> decision = new JComboBox<>(
            new String[]{"Submitted", "Under Review", "Shortlisted", "Approved", "Rejected"});
    private final JTextArea feedback = new JTextArea(4, 24);
    private final JLabel message = new JLabel(" ");
    private List<AdminApplicationModel> allApplications = new ArrayList<>();
    private List<AdminApplicationModel> visibleApplications = new ArrayList<>();
    private AdminApplicationModel selected;

    public AdminApplicationsView(AdminManagementController controller) {
        this(controller, null);
    }

    public AdminApplicationsView(AdminManagementController controller, Consumer<String> onShortlisted) {
        this.controller = controller;
        this.onShortlisted = onShortlisted;
        Theme.install();
        setLayout(new BorderLayout(0, 15));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));
        add(createPageHeader(), BorderLayout.NORTH);
        add(createBody(), BorderLayout.CENTER);
        loadApplications();
    }

    private JPanel createPageHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 12));
        header.setBackground(Theme.BACKGROUND);
        JPanel titleBlock = new JPanel();
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.setBackground(Theme.BACKGROUND);
        JLabel title = new JLabel("Applications Review");
        Theme.stylePageTitle(title);
        JLabel description = new JLabel("Review student submissions and publish committee decisions.");
        Theme.styleMutedLabel(description);
        titleBlock.add(title);
        titleBlock.add(Box.createVerticalStrut(5));
        titleBlock.add(description);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filters.setBackground(Theme.BACKGROUND);
        JLabel statusFilterLabel = new JLabel("Filter by status:");
        statusFilterLabel.setFont(Theme.SMALL);
        statusFilterLabel.setForeground(Theme.MUTED);
        statusFilter.setFont(Theme.NORMAL);
        Theme.styleInput(statusFilter);
        filters.add(statusFilterLabel);
        filters.add(statusFilter);

        header.add(titleBlock, BorderLayout.NORTH);
        header.add(filters, BorderLayout.SOUTH);
        statusFilter.addActionListener(event -> renderRows());
        return header;
    }

    private JSplitPane createBody() {
        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) showSelected();
        });
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));

        JPanel details = createDetailsPanel();
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScroll, details);
        split.setResizeWeight(0.58);
        split.setDividerSize(8);
        split.setBorder(BorderFactory.createEmptyBorder());
        return split;
    }

    private JPanel createDetailsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Theme.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(15, 16, 14, 16)));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(Theme.WHITE);
        detailHeading.setFont(Theme.DISPLAY.deriveFont(Font.BOLD, 18f));
        detailHeading.setForeground(Theme.TEXT);
        applicantSummary.setFont(Theme.SMALL);
        applicantSummary.setForeground(Theme.MUTED);
        contactSummary.setFont(Theme.SMALL);
        contactSummary.setForeground(Theme.MUTED);
        academicSummary.setFont(Theme.SMALL);
        academicSummary.setForeground(Theme.TEXT_SECONDARY);
        top.add(detailHeading);
        top.add(Box.createVerticalStrut(6));
        top.add(applicantSummary);
        top.add(Box.createVerticalStrut(3));
        top.add(contactSummary);
        top.add(Box.createVerticalStrut(3));
        top.add(academicSummary);

        narrative.setBackground(Theme.WHITE);
        statement.setEditable(false);
        statement.setLineWrap(true);
        statement.setWrapStyleWord(true);
        statement.setFont(Theme.NORMAL.deriveFont(12f));
        statement.setForeground(Theme.TEXT_SECONDARY);
        statement.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Statement of purpose"),
                BorderFactory.createEmptyBorder(3, 5, 3, 5)));
        statementScroll.setPreferredSize(new Dimension(0, 110));
        statementScroll.setVisible(false);
        documentsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        documentsList.setFont(Theme.SMALL);
        Theme.styleInput(documentsList);
        openAttachmentButton.setEnabled(false);
        Theme.styleQuietButton(openAttachmentButton);
        openAttachmentButton.addActionListener(event -> openSelectedAttachment());
        documentsList.addListSelectionListener(event -> {
            SubmittedDocument document = documentsList.getSelectedValue();
            openAttachmentButton.setEnabled(document != null && !document.storedPath.isEmpty());
        });
        JPanel attachments = new JPanel(new BorderLayout(0, 6));
        attachments.setBackground(Theme.WHITE);
        attachments.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Submitted documents"),
            BorderFactory.createEmptyBorder(3, 5, 3, 5)));
        attachments.add(new JScrollPane(documentsList), BorderLayout.CENTER);
        attachments.add(openAttachmentButton, BorderLayout.SOUTH);
        narrative.add(statementScroll, BorderLayout.NORTH);
        narrative.add(attachments, BorderLayout.CENTER);

        JPanel review = new JPanel();
        review.setLayout(new BoxLayout(review, BoxLayout.Y_AXIS));
        review.setBackground(Theme.WHITE);
        JLabel decisionLabel = fieldLabel("Decision status");
        Theme.styleInput(decision);
        feedback.setLineWrap(true);
        feedback.setWrapStyleWord(true);
        feedback.setFont(Theme.NORMAL);
        Theme.styleInput(feedback);
        JButton save = new JButton("Save decision");
        Theme.styleButton(save);
        save.setAlignmentX(LEFT_ALIGNMENT);
        message.setFont(Theme.SMALL);
        message.setForeground(Theme.ERROR);
        review.add(decisionLabel);
        review.add(Box.createVerticalStrut(5));
        review.add(decision);
        review.add(Box.createVerticalStrut(10));
        review.add(fieldLabel("Committee feedback"));
        review.add(Box.createVerticalStrut(5));
        review.add(new JScrollPane(feedback));
        review.add(Box.createVerticalStrut(7));
        review.add(message);
        review.add(Box.createVerticalStrut(5));
        review.add(save);
        save.addActionListener(event -> saveDecision());

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setBackground(Theme.WHITE);
        center.add(narrative, BorderLayout.CENTER);
        center.add(review, BorderLayout.SOUTH);
        panel.add(top, BorderLayout.NORTH);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private void loadApplications() {
        try {
            allApplications = controller.getApplications();
            renderRows();
        } catch (IllegalStateException exception) {
            message.setText(exception.getMessage());
            allApplications = new ArrayList<>();
            renderRows();
        }
    }

    private void renderRows() {
        String filter = (String) statusFilter.getSelectedItem();
        visibleApplications = new ArrayList<>();
        tableModel.setRowCount(0);
        for (AdminApplicationModel application : allApplications) {
            if (filter != null && !"All".equals(filter) && !filter.equals(application.status)) continue;
            visibleApplications.add(application);
            tableModel.addRow(new Object[]{application.submittedAt.toLocalDate(),
                    application.applicantName, application.scholarshipTitle,
                    application.cgpa, application.status});
        }
        if (visibleApplications.isEmpty()) clearDetails();
    }

    private void showSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= visibleApplications.size()) {
            clearDetails();
            return;
        }
        selected = visibleApplications.get(row);
        detailHeading.setText(selected.applicantName);
        applicantSummary.setText(selected.trackingId + "  ·  " + selected.category + "-based");
        contactSummary.setText(selected.email + "  ·  " + selected.phoneNumber);
        academicSummary.setText("Reg. " + selected.registrationNumber + "  ·  CGPA "
                + selected.cgpa + (selected.incomeRange.isEmpty()
                        ? "" : "  ·  Income " + selected.incomeRange));
        String statementText = selected.statementOfPurpose == null
                ? "" : selected.statementOfPurpose.trim();
        statement.setText(statementText);
        statementScroll.setVisible(!statementText.isEmpty());
        narrative.revalidate();
        narrative.repaint();
        documentsModel.clear();
        for (SubmittedDocument document : selected.documents) documentsModel.addElement(document);
        openAttachmentButton.setEnabled(false);
        decision.setSelectedItem(selected.status);
        feedback.setText(selected.feedback);
        message.setText(" ");
    }

    private void clearDetails() {
        selected = null;
        detailHeading.setText("Select an application to review.");
        applicantSummary.setText(" ");
        contactSummary.setText(" ");
        academicSummary.setText(" ");
        statement.setText("");
        statementScroll.setVisible(false);
        narrative.revalidate();
        narrative.repaint();
        documentsModel.clear();
        openAttachmentButton.setEnabled(false);
        feedback.setText("");
    }

    private void saveDecision() {
        if (selected == null) {
            message.setText("Select an application first.");
            return;
        }
        try {
            String chosenStatus = (String) decision.getSelectedItem();
            String scholarshipTitle = selected.scholarshipTitle;
            controller.saveDecision(selected, chosenStatus, feedback.getText());
            message.setForeground(Theme.SUCCESS);
            message.setText("Decision saved and visible to the student.");
            loadApplications();
            if ("Shortlisted".equals(chosenStatus) && onShortlisted != null) {
                onShortlisted.accept(scholarshipTitle);
            }
        } catch (IllegalArgumentException | IllegalStateException exception) {
            message.setForeground(Theme.ERROR);
            message.setText(exception.getMessage());
        }
    }

    private void openSelectedAttachment() {
        try {
            ApplicationDocumentStorage.open(documentsList.getSelectedValue());
        } catch (IOException exception) {
            javax.swing.JOptionPane.showMessageDialog(this, exception.getMessage(),
                    "Unable to open attachment", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private static JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.NORMAL.deriveFont(Font.BOLD, 12f));
        label.setForeground(Theme.TEXT_SECONDARY);
        return label;
    }
}