package view;

import Theme.Theme;
import model.ApplicationFeedbackModel;
import model.ScholarshipModel;
import model.StudentDashboardModel;
import model.StudentNotificationModel;
import model.UserModel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public final class StudentOverviewView extends JPanel {
    public StudentOverviewView(UserModel user, StudentDashboardModel dashboard,
            Runnable onBrowseScholarships, Runnable onResumeDraft, Runnable onFeedback,
            Runnable onNotifications) {
        Theme.install();
        setLayout(new BorderLayout(0, 20));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(25, 30, 24, 30));

        JPanel pageHeader = new JPanel();
        pageHeader.setLayout(new BoxLayout(pageHeader, BoxLayout.Y_AXIS));
        pageHeader.setBackground(Theme.BACKGROUND);
        String firstName = user.name.trim().split("\\s+")[0];
        JLabel title = new JLabel("Welcome back, " + firstName);
        Theme.stylePageTitle(title);
        JLabel account = new JLabel("Student  ·  Reg. " + user.registrationNumber
                + "  ·  " + user.email);
        Theme.styleMutedLabel(account);
        pageHeader.add(title);
        pageHeader.add(Box.createVerticalStrut(5));
        pageHeader.add(account);
        if (!dashboard.dataNotice.isEmpty()) {
            pageHeader.add(Box.createVerticalStrut(8));
            JLabel warning = new JLabel(dashboard.dataNotice);
            warning.setForeground(Theme.WARNING);
            warning.setFont(Theme.SMALL);
            pageHeader.add(warning);
        }
        add(pageHeader, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setBackground(Theme.BACKGROUND);
        JPanel metrics = createMetrics(dashboard, onBrowseScholarships,
            onResumeDraft, onFeedback, onNotifications);
        content.add(metrics, BorderLayout.NORTH);
        content.add(createActivityColumns(dashboard, onBrowseScholarships,
                onFeedback, onNotifications), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    private JPanel createMetrics(StudentDashboardModel dashboard, Runnable onBrowse,
            Runnable onResumeDraft, Runnable onFeedback, Runnable onNotifications) {
        JPanel strip = new JPanel(new GridLayout(1, 4, 1, 1));
        strip.setBackground(Theme.SOFT_BORDER);
        strip.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        strip.add(createMetric("Open scholarships", dashboard.openScholarships.size(),
                "Accepting applications", onBrowse));
        strip.add(createMetric("My applications", dashboard.applications.size(),
            "Drafts and submitted", onFeedback));
        strip.add(createMetric("Saved draft", dashboard.draft == null ? 0 : 1,
                dashboard.draft == null ? "None in progress" : "Ready to continue",
                dashboard.draft == null ? null : onResumeDraft));
        strip.add(createMetric("Notifications", dashboard.notifications.size(),
                "Recent updates", onNotifications));
        return strip;
    }

    private JButton createMetric(String label, int value, String hint, Runnable action) {
        JButton tile = new JButton();
        tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
        tile.setBackground(Theme.WHITE);
        tile.setForeground(Theme.TEXT);
        tile.setOpaque(true);
        tile.setFocusPainted(false);
        tile.setBorder(BorderFactory.createEmptyBorder(15, 17, 15, 12));
        tile.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        JLabel metricLabel = new JLabel(label);
        metricLabel.setFont(Theme.SMALL.deriveFont(java.awt.Font.BOLD));
        metricLabel.setForeground(Theme.MUTED);
        JLabel metricValue = new JLabel(String.valueOf(value));
        metricValue.setFont(Theme.DISPLAY.deriveFont(java.awt.Font.BOLD, 28f));
        metricValue.setForeground(Theme.TEXT);
        JLabel metricHint = new JLabel(hint);
        metricHint.setFont(Theme.SMALL);
        metricHint.setForeground(Theme.MUTED);
        tile.add(metricLabel);
        tile.add(Box.createVerticalStrut(8));
        tile.add(metricValue);
        tile.add(Box.createVerticalStrut(3));
        tile.add(metricHint);
        if (action == null) {
            tile.setEnabled(false);
        } else {
            tile.addActionListener(event -> action.run());
        }
        return tile;
    }

    private JPanel createActivityColumns(StudentDashboardModel dashboard,
            Runnable onBrowse, Runnable onFeedback, Runnable onNotifications) {
        JPanel columns = new JPanel(new GridLayout(1, 2, 18, 0));
        columns.setBackground(Theme.BACKGROUND);
        columns.add(createScholarshipSection(dashboard.openScholarships, onBrowse));

        JPanel activity = new JPanel(new GridLayout(2, 1, 0, 14));
        activity.setBackground(Theme.BACKGROUND);
        activity.add(createNotificationSection(dashboard.notifications, onNotifications));
        activity.add(createApplicationSection(dashboard.applications, onFeedback));
        columns.add(activity);
        return columns;
    }

    private JPanel createScholarshipSection(List<ScholarshipModel> scholarships, Runnable onBrowse) {
        DefaultTableModel tableModel = new DefaultTableModel(
                new String[]{"Title", "Program", "Deadline", "Remaining"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (ScholarshipModel scholarship : scholarships.subList(0,
                Math.min(scholarships.size(), 5))) {
            long days = ChronoUnit.DAYS.between(LocalDate.now(), scholarship.deadline);
            tableModel.addRow(new Object[]{scholarship.title, scholarship.program,
                    scholarship.deadline, days == 0 ? "Today" : days + "d"});
        }
        JTable table = new JTable(tableModel);
        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent event) {
                if (event.getClickCount() == 2) onBrowse.run();
            }
        });
        return createSection("Open scholarships", "View all", onBrowse,
                scholarships.isEmpty() ? emptyState("No scholarships are currently open.")
                        : new JScrollPane(table));
    }

    private JPanel createNotificationSection(List<StudentNotificationModel> notifications,
            Runnable onViewAll) {
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(Theme.WHITE);
        List<StudentNotificationModel> recent = notifications.subList(0,
                Math.min(notifications.size(), 4));
        if (recent.isEmpty()) {
            list.add(emptyState("No notifications right now."));
        } else {
            for (StudentNotificationModel notification : recent) {
                JPanel item = new JPanel(new BorderLayout(8, 3));
                item.setBackground(Theme.WHITE);
                item.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.SOFT_BORDER),
                        BorderFactory.createEmptyBorder(9, 14, 9, 14)));
                JLabel meta = new JLabel(notification.type + "  ·  " + notification.date);
                meta.setFont(Theme.SMALL);
                meta.setForeground(Theme.MUTED);
                JLabel detail = new JLabel(notification.message);
                detail.setFont(Theme.NORMAL.deriveFont(12f));
                detail.setForeground(Theme.TEXT_SECONDARY);
                item.add(meta, BorderLayout.NORTH);
                item.add(detail, BorderLayout.CENTER);
                list.add(item);
            }
        }
        return createSection("Recent notifications", "View all", onViewAll,
                new JScrollPane(list));
    }

    private JPanel createApplicationSection(List<ApplicationFeedbackModel> applications,
            Runnable onViewAll) {
        DefaultTableModel tableModel = new DefaultTableModel(
                new String[]{"Scholarship", "Tracking ID", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (ApplicationFeedbackModel application : applications.subList(0,
                Math.min(applications.size(), 3))) {
            tableModel.addRow(new Object[]{application.scholarshipTitle,
                application.trackingId.isEmpty() ? "-" : application.trackingId,
                application.status});
        }
        JTable table = new JTable(tableModel);
        Theme.styleTable(table);
        return createSection("My applications", "View feedback", onViewAll,
                applications.isEmpty() ? emptyState("No applications yet.")
                        : new JScrollPane(table));
    }

    private JPanel createSection(String title, String actionText, Runnable action,
            Component body) {
        JPanel section = new JPanel(new BorderLayout());
        section.setBackground(Theme.WHITE);
        section.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.SOFT_BORDER),
                BorderFactory.createEmptyBorder(12, 14, 11, 12)));
        JLabel heading = new JLabel(title);
        heading.setFont(Theme.NORMAL.deriveFont(java.awt.Font.BOLD, 13f));
        heading.setForeground(Theme.TEXT);
        JButton link = new JButton(actionText);
        link.setFont(Theme.SMALL.deriveFont(java.awt.Font.BOLD));
        link.setForeground(Theme.SECONDARY);
        link.setBorder(BorderFactory.createEmptyBorder(3, 5, 3, 5));
        link.setFocusPainted(false);
        link.setOpaque(false);
        link.addActionListener(event -> action.run());
        header.add(heading, BorderLayout.WEST);
        header.add(link, BorderLayout.EAST);
        section.add(header, BorderLayout.NORTH);
        section.add(body, BorderLayout.CENTER);
        return section;
    }

    private JLabel emptyState(String message) {
        JLabel empty = new JLabel(message, SwingConstants.CENTER);
        empty.setFont(Theme.SMALL);
        empty.setForeground(Theme.MUTED);
        empty.setBorder(BorderFactory.createEmptyBorder(24, 12, 24, 12));
        return empty;
    }
}