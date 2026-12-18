package view.studentactivity;

import model.ApplicationFeedbackModel;
import Theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.RowFilter;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class FeedbackView extends JPanel {
    public FeedbackView(List<ApplicationFeedbackModel> applications, Runnable onBack) {
        Theme.install();
        setLayout(new BorderLayout(8, 8));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel heading = new JLabel("My Applications");
        Theme.stylePageTitle(heading);
        JLabel description = new JLabel(
            "Track saved drafts, submissions, and review committee feedback.");
        Theme.styleMutedLabel(description);
        JPanel pageHeading = new JPanel();
        pageHeading.setLayout(new javax.swing.BoxLayout(pageHeading, javax.swing.BoxLayout.Y_AXIS));
        pageHeading.setBackground(Theme.BACKGROUND);
        pageHeading.add(heading);
        pageHeading.add(javax.swing.Box.createVerticalStrut(5));
        pageHeading.add(description);
        add(pageHeading, BorderLayout.NORTH);

        DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Date", "Scholarship", "Tracking ID", "Status", "Feedback"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (ApplicationFeedbackModel application : applications) {
            String feedback = application.feedback.trim().isEmpty()
                ? ("Draft".equals(application.status) ? "Not submitted yet."
                    : "No feedback has been provided yet.")
                : application.feedback;
                tableModel.addRow(new Object[]{application.submittedAt == null
                    ? "-" : application.submittedAt.toLocalDate(),
                application.scholarshipTitle,
                application.trackingId.isEmpty() ? "-" : application.trackingId,
                application.status, feedback});
        }
        JTable table = new JTable(tableModel);
        Theme.styleTable(table);
        if (applications.isEmpty()) {
            JLabel emptyState = new JLabel("No scholarship applications yet.", SwingConstants.CENTER);
            emptyState.setFont(Theme.NORMAL);
            emptyState.setForeground(Theme.SECONDARY);
            add(emptyState, BorderLayout.CENTER);
        } else {
            JComboBox<String> statusFilter = new JComboBox<>(new String[]{
                    "All", "Draft", "Submitted", "Under Review", "Shortlisted", "Approved", "Rejected"});
            JTextField search = new JTextField(22);
            search.setToolTipText("Search scholarship, tracking ID, status, or feedback");
            Theme.styleInput(statusFilter);
            Theme.styleInput(search);
            JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
            filters.setBackground(Theme.BACKGROUND);
            filters.add(statusFilter);
            filters.add(search);

            TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
            table.setRowSorter(sorter);
            Runnable applyFilters = () -> {
                List<RowFilter<Object, Object>> filtersToApply = new ArrayList<>();
                String status = (String) statusFilter.getSelectedItem();
                if (status != null && !"All".equals(status)) {
                    filtersToApply.add(RowFilter.regexFilter("^" + Pattern.quote(status) + "$", 3));
                }
                String query = search.getText().trim();
                if (!query.isEmpty()) {
                    filtersToApply.add(RowFilter.regexFilter("(?i)" + Pattern.quote(query)));
                }
                sorter.setRowFilter(filtersToApply.isEmpty()
                        ? null : RowFilter.andFilter(filtersToApply));
            };
            statusFilter.addActionListener(event -> applyFilters.run());
            search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                @Override
                public void insertUpdate(javax.swing.event.DocumentEvent event) {
                    applyFilters.run();
                }

                @Override
                public void removeUpdate(javax.swing.event.DocumentEvent event) {
                    applyFilters.run();
                }

                @Override
                public void changedUpdate(javax.swing.event.DocumentEvent event) {
                    applyFilters.run();
                }
            });
            table.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent event) {
                    if (event.getClickCount() != 2) return;
                    int row = table.convertRowIndexToModel(table.getSelectedRow());
                    if (row < 0 || row >= applications.size()) return;
                    ApplicationFeedbackModel application = applications.get(row);
                        String feedback = application.feedback.trim().isEmpty()
                            ? ("Draft".equals(application.status) ? "Not submitted yet."
                                : "No feedback has been provided yet.")
                            : application.feedback;
                    javax.swing.JOptionPane.showMessageDialog(FeedbackView.this,
                                "Tracking ID: " + (application.trackingId.isEmpty()
                                    ? "Not assigned" : application.trackingId) + "\n"
                                    + "Scholarship: " + application.scholarshipTitle + "\n"
                                    + "Status: " + application.status + "\n\n"
                                    + feedback,
                            "Application Feedback", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                }
            });
            JScrollPane tableScroll = new JScrollPane(table);
            tableScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
            JPanel content = new JPanel(new BorderLayout(0, 10));
            content.setBackground(Theme.BACKGROUND);
            content.add(filters, BorderLayout.NORTH);
            content.add(tableScroll, BorderLayout.CENTER);
            add(content, BorderLayout.CENTER);
        }

        JButton backButton = new JButton("Back");
        Theme.styleQuietButton(backButton);
        backButton.addActionListener(event -> onBack.run());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(backButton);
        add(actions, BorderLayout.SOUTH);
    }
}