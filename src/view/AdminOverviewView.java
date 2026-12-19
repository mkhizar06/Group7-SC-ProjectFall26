package view;

import Theme.Theme;
import controller.AdminManagementController;
import model.AdminApplicationModel;
import model.AdminScholarshipModel;
import model.UserModel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

public final class AdminOverviewView extends JPanel {
    public AdminOverviewView(UserModel user, AdminManagementController controller,
            Runnable onApplications, Runnable onScholarships) {
        Theme.install();
        setLayout(new BorderLayout(0, 20));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(25, 30, 24, 30));

        List<AdminApplicationModel> applications = new ArrayList<>();
        List<AdminScholarshipModel> scholarships = new ArrayList<>();
        String error = "";
        try {
            applications = controller.getApplications();
        } catch (IllegalStateException exception) {
            error = exception.getMessage();
        }
        try {
            scholarships = controller.getScholarships();
        } catch (IllegalStateException exception) {
            error = error.isEmpty() ? exception.getMessage() : error + " " + exception.getMessage();
        }

        int pendingCount = 0;
        int approvedCount = 0;
        for (AdminApplicationModel app : applications) {
            if ("Submitted".equals(app.status) || "Under Review".equals(app.status)) pendingCount++;
            if ("Approved".equals(app.status)) approvedCount++;
        }
        int openCount = 0;
        for (AdminScholarshipModel item : scholarships) {
            if ("ACTIVE".equalsIgnoreCase(item.status)
                    && AdminManagementController.isOpen(item.scholarship)) openCount++;
        }

        JPanel pageHeader = new JPanel();
        pageHeader.setLayout(new BoxLayout(pageHeader, BoxLayout.Y_AXIS));
        pageHeader.setBackground(Theme.BACKGROUND);
        JLabel title = new JLabel("Administrator Dashboard");
        Theme.stylePageTitle(title);
        JLabel subtitle = new JLabel(user.name + "  ·  Scholarship administration");
        Theme.styleMutedLabel(subtitle);
        pageHeader.add(title);
        pageHeader.add(Box.createVerticalStrut(5));
        pageHeader.add(subtitle);
        if (!error.isEmpty()) {
            JLabel errorLabel = new JLabel(error);
            errorLabel.setForeground(Theme.WARNING);
            errorLabel.setFont(Theme.SMALL);
            pageHeader.add(Box.createVerticalStrut(7));
            pageHeader.add(errorLabel);
        }
        add(pageHeader, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setBackground(Theme.BACKGROUND);
        JPanel metrics = new JPanel(new GridLayout(1, 4, 1, 1));
        metrics.setBackground(Theme.SOFT_BORDER);
        metrics.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        metrics.add(metric("Total applications", applications.size(), "Across all scholarships", onApplications));
        metrics.add(metric("Pending review", pendingCount, "Submitted or under review", onApplications));
        metrics.add(metric("Approved awards", approvedCount, "Single-award policy active", onApplications));
        metrics.add(metric("Open scholarships", openCount, scholarships.size() + " total posted", onScholarships));
        content.add(metrics, BorderLayout.NORTH);
        content.add(createTables(applications, scholarships, onApplications, onScholarships),
                BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    private JButton metric(String label, int value, String hint, Runnable action) {
        JButton tile = new JButton();
        tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
        tile.setBackground(Theme.WHITE);
        tile.setOpaque(true);
        tile.setFocusPainted(false);
        tile.setBorder(BorderFactory.createEmptyBorder(15, 17, 15, 12));
        tile.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        JLabel metricLabel = new JLabel(label);
        metricLabel.setFont(Theme.SMALL.deriveFont(Font.BOLD));
        metricLabel.setForeground(Theme.MUTED);
        JLabel metricValue = new JLabel(String.valueOf(value));
        metricValue.setFont(Theme.DISPLAY.deriveFont(Font.BOLD, 28f));
        metricValue.setForeground(Theme.TEXT);
        JLabel metricHint = new JLabel(hint);
        metricHint.setFont(Theme.SMALL);
        metricHint.setForeground(Theme.MUTED);
        tile.add(metricLabel);
        tile.add(Box.createVerticalStrut(8));
        tile.add(metricValue);
        tile.add(Box.createVerticalStrut(3));
        tile.add(metricHint);
        tile.addActionListener(event -> action.run());
        return tile;
    }

    private JPanel createTables(List<AdminApplicationModel> applications,
            List<AdminScholarshipModel> scholarships, Runnable onApplications,
            Runnable onScholarships) {
        JPanel panels = new JPanel(new GridLayout(1, 2, 16, 0));
        panels.setBackground(Theme.BACKGROUND);

        DefaultTableModel reviewModel = new DefaultTableModel(
                new String[]{"Applicant", "Scholarship", "CGPA", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        applications.stream()
                .filter(app -> "Submitted".equals(app.status) || "Under Review".equals(app.status))
                .limit(6)
                .forEach(app -> reviewModel.addRow(new Object[]{app.applicantName,
                        app.scholarshipTitle, app.cgpa, app.status}));
        JTable reviewTable = new JTable(reviewModel);
        Theme.styleTable(reviewTable);
        panels.add(section("Review queue", "All applications", onApplications,
                applications.isEmpty() ? empty("No applications have been submitted yet.")
                        : new JScrollPane(reviewTable)));

        DefaultTableModel scheduleModel = new DefaultTableModel(
                new String[]{"Scholarship", "Deadline", "Applicants", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (AdminScholarshipModel item : scholarships.subList(0, Math.min(6, scholarships.size()))) {
            String window = "ACTIVE".equalsIgnoreCase(item.status)
                    && AdminManagementController.isOpen(item.scholarship) ? "Open" : "Closed";
            scheduleModel.addRow(new Object[]{item.scholarship.title,
                    item.scholarship.deadline, item.applicantCount, window});
        }
        JTable scheduleTable = new JTable(scheduleModel);
        Theme.styleTable(scheduleTable);
        panels.add(section("Scholarship schedule", "Manage", onScholarships,
                scholarships.isEmpty() ? empty("No scholarships have been posted.")
                        : new JScrollPane(scheduleTable)));
        return panels;
    }

    private JPanel section(String title, String actionText, Runnable action,
            java.awt.Component body) {
        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(Theme.WHITE);
        section.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.SOFT_BORDER),
                BorderFactory.createEmptyBorder(12, 14, 11, 12)));
        JLabel label = new JLabel(title);
        label.setForeground(Theme.TEXT);
        label.setFont(Theme.NORMAL.deriveFont(Font.BOLD, 13f));
        JButton link = new JButton(actionText);
        link.setForeground(Theme.SECONDARY);
        link.setFont(Theme.SMALL.deriveFont(Font.BOLD));
        link.setBorder(BorderFactory.createEmptyBorder(3, 5, 3, 5));
        link.setFocusPainted(false);
        link.setOpaque(false);
        link.addActionListener(event -> action.run());
        header.add(label, BorderLayout.WEST);
        header.add(link, BorderLayout.EAST);
        section.add(header, BorderLayout.NORTH);
        section.add(body, BorderLayout.CENTER);
        return section;
    }

    private JLabel empty(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(Theme.MUTED);
        label.setFont(Theme.SMALL);
        label.setBorder(BorderFactory.createEmptyBorder(28, 12, 28, 12));
        return label;
    }
}