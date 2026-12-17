package view.studentactivity;

import model.StudentNotificationModel;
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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.regex.Pattern;

public class NotificationsView extends JPanel {
    public NotificationsView(List<StudentNotificationModel> notifications, Runnable onBack) {
        Theme.install();
        setLayout(new BorderLayout(8, 8));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel heading = new JLabel("Notifications");
        Theme.stylePageTitle(heading);
        JLabel description = new JLabel(
            "Status updates, application confirmations, deadlines, and announcements.");
        Theme.styleMutedLabel(description);
        JPanel pageHeading = new JPanel();
        pageHeading.setLayout(new javax.swing.BoxLayout(pageHeading, javax.swing.BoxLayout.Y_AXIS));
        pageHeading.setBackground(Theme.BACKGROUND);
        pageHeading.add(heading);
        pageHeading.add(javax.swing.Box.createVerticalStrut(5));
        pageHeading.add(description);
        add(pageHeading, BorderLayout.NORTH);

        DefaultTableModel tableModel = new DefaultTableModel(
                new String[]{"Date", "Update", "Details"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (StudentNotificationModel notification : notifications) {
            tableModel.addRow(new Object[]{notification.date, notification.type, notification.message});
        }
        JTable table = new JTable(tableModel);
        Theme.styleTable(table);
        if (notifications.isEmpty()) {
            JLabel emptyState = new JLabel("No notifications right now.", SwingConstants.CENTER);
            emptyState.setFont(Theme.NORMAL);
            emptyState.setForeground(Theme.SECONDARY);
            add(emptyState, BorderLayout.CENTER);
        } else {
            LinkedHashSet<String> types = new LinkedHashSet<>();
            types.add("All");
            for (StudentNotificationModel notification : notifications) types.add(notification.type);
            JComboBox<String> typeFilter = new JComboBox<>(types.toArray(new String[0]));
            JTextField search = new JTextField(22);
            search.setToolTipText("Search notification details");
            Theme.styleInput(typeFilter);
            Theme.styleInput(search);
            JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
            filters.setBackground(Theme.BACKGROUND);
            filters.add(typeFilter);
            filters.add(search);

            TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
            table.setRowSorter(sorter);
            Runnable applyFilters = () -> {
                List<RowFilter<Object, Object>> activeFilters = new ArrayList<>();
                String type = (String) typeFilter.getSelectedItem();
                if (type != null && !"All".equals(type)) {
                    activeFilters.add(RowFilter.regexFilter("^" + Pattern.quote(type) + "$", 1));
                }
                String query = search.getText().trim();
                if (!query.isEmpty()) {
                    activeFilters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(query)));
                }
                sorter.setRowFilter(activeFilters.isEmpty()
                        ? null : RowFilter.andFilter(activeFilters));
            };
            typeFilter.addActionListener(event -> applyFilters.run());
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