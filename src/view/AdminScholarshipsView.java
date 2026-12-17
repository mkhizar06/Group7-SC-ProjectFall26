package view;

import Theme.Theme;
import controller.AdminManagementController;
import model.AdminScholarshipModel;
import model.ScholarshipModel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class AdminScholarshipsView extends JPanel {
    private final AdminManagementController controller;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Title", "Category", "Program", "Opening", "Deadline", "Amount", "Applicants", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private List<AdminScholarshipModel> scholarships = new ArrayList<>();
    private final JLabel notice = new JLabel(" ");

    public AdminScholarshipsView(AdminManagementController controller) {
        this.controller = controller;
        Theme.install();
        setLayout(new BorderLayout(0, 15));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));
        add(createHeader(), BorderLayout.NORTH);
        Theme.styleTable(table);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        add(tableScroll, BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(Theme.BACKGROUND);
        notice.setFont(Theme.SMALL);
        notice.setForeground(Theme.MUTED);
        footer.add(notice, BorderLayout.WEST);
        add(footer, BorderLayout.SOUTH);
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent event) {
                if (event.getClickCount() == 2) editSelected();
            }
        });
        reload();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(14, 12));
        header.setBackground(Theme.BACKGROUND);
        JPanel titleBlock = new JPanel();
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleBlock.setBackground(Theme.BACKGROUND);
        JLabel title = new JLabel("Manage Scholarships");
        Theme.stylePageTitle(title);
        JLabel description = new JLabel(
                "Publish awards or update eligibility, value, and application dates.");
        Theme.styleMutedLabel(description);
        titleBlock.add(title);
        titleBlock.add(Box.createVerticalStrut(5));
        titleBlock.add(description);

        JButton create = new JButton("New scholarship");
        Theme.styleButton(create);
        create.addActionListener(event -> openEditor(null));
        header.add(titleBlock, BorderLayout.WEST);
        header.add(create, BorderLayout.EAST);
        return header;
    }

    private void reload() {
        try {
            scholarships = controller.getScholarships();
            renderRows();
            notice.setForeground(Theme.MUTED);
            notice.setText("Showing " + scholarships.size() + " scholarships.");
        } catch (IllegalStateException exception) {
            scholarships = new ArrayList<>();
            renderRows();
            notice.setForeground(Theme.ERROR);
            notice.setText(exception.getMessage());
        }
    }

    private void renderRows() {
        tableModel.setRowCount(0);
        for (AdminScholarshipModel item : scholarships) {
            ScholarshipModel scholarship = item.scholarship;
            tableModel.addRow(new Object[]{scholarship.title, scholarship.category,
                    scholarship.program, date(scholarship.openingDate), date(scholarship.deadline),
                    String.format("PKR %,.0f", scholarship.amount), item.applicantCount, item.status});
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row >= 0 && row < scholarships.size()) openEditor(scholarships.get(row));
    }

    private void openEditor(AdminScholarshipModel selected) {
        ScholarshipModel current = selected == null ? null : selected.scholarship;
        JDialog dialog = new JDialog(javax.swing.SwingUtilities.getWindowAncestor(this),
                selected == null ? "New scholarship" : "Edit scholarship",
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(Theme.BACKGROUND);

        JPanel form = new JPanel(new java.awt.GridBagLayout());
        Theme.styleCard(form);
        java.awt.GridBagConstraints constraints = new java.awt.GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        constraints.insets = new java.awt.Insets(0, 0, 10, 0);

        JTextField title = new JTextField(current == null ? "" : current.title, 24);
        Theme.styleInput(title);
        addField(form, constraints, "Title", title);

        JComboBox<String> category = new JComboBox<>(new String[]{"Need", "Merit"});
        category.setSelectedItem(current == null ? "Need" : current.category);
        Theme.styleInput(category);
        addField(form, constraints, "Category", category);

        JComboBox<String> program = new JComboBox<>(new String[]{"BS", "MS/MPhil", "PhD"});
        program.setSelectedItem(current == null ? "BS" : current.program);
        Theme.styleInput(program);
        addField(form, constraints, "Program", program);

        LocalDate today = LocalDate.now();
        JTextField openingDate = new JTextField(current == null ? today.toString()
                : date(current.openingDate), 24);
        JTextField deadline = new JTextField(current == null ? today.plusDays(35).toString()
                : date(current.deadline), 24);
        Theme.styleInput(openingDate);
        Theme.styleInput(deadline);
        addField(form, constraints, "Opening date (YYYY-MM-DD)", openingDate);
        addField(form, constraints, "Deadline (YYYY-MM-DD)", deadline);

        JTextField amount = new JTextField(current == null ? "0" : String.valueOf(current.amount), 24);
        Theme.styleInput(amount);
        addField(form, constraints, "Award amount (PKR)", amount);

        JTextArea description = new JTextArea(current == null ? "" : current.description, 3, 24);
        Theme.styleInput(description);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        addField(form, constraints, "Description", new JScrollPane(description));

        JTextArea eligibility = new JTextArea(current == null ? "" : current.eligibility, 3, 24);
        Theme.styleInput(eligibility);
        eligibility.setLineWrap(true);
        eligibility.setWrapStyleWord(true);
        addField(form, constraints, "Eligibility criteria", new JScrollPane(eligibility));

        JLabel error = new JLabel(" ");
        error.setFont(Theme.SMALL);
        error.setForeground(Theme.ERROR);
        constraints.gridy++;
        form.add(error, constraints);

        JButton cancel = new JButton("Cancel");
        Theme.styleQuietButton(cancel);
        cancel.addActionListener(event -> dialog.dispose());
        JButton save = new JButton(selected == null ? "Publish scholarship" : "Save changes");
        Theme.styleButton(save);
        save.addActionListener(event -> {
            try {
                double numericAmount = Double.parseDouble(amount.getText().trim());
                ScholarshipModel value = new ScholarshipModel(current == null ? 0 : current.id,
                        title.getText(), (String) category.getSelectedItem(),
                        (String) program.getSelectedItem(), description.getText(),
                        eligibility.getText(), numericAmount,
                        LocalDate.parse(openingDate.getText().trim()),
                        LocalDate.parse(deadline.getText().trim()));
                controller.saveScholarship(value);
                dialog.dispose();
                reload();
            } catch (NumberFormatException exception) {
                error.setText("Enter a valid award amount.");
            } catch (java.time.format.DateTimeParseException exception) {
                error.setText("Enter dates using YYYY-MM-DD.");
            } catch (IllegalArgumentException | IllegalStateException exception) {
                error.setText(exception.getMessage());
            }
        });
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setBackground(Theme.WHITE);
        actions.add(cancel);
        actions.add(save);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(Theme.WHITE);
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 14, 14, 14));
        bottom.add(actions, BorderLayout.EAST);

        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(BorderFactory.createEmptyBorder());
        dialog.add(formScroll, BorderLayout.CENTER);
        dialog.add(bottom, BorderLayout.SOUTH);
        dialog.setSize(520, 690);
        dialog.setMinimumSize(new Dimension(460, 580));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private static void addField(JPanel form, java.awt.GridBagConstraints constraints,
            String labelText, java.awt.Component field) {
        JLabel label = new JLabel(labelText);
        label.setFont(Theme.NORMAL.deriveFont(Font.BOLD, 12f));
        label.setForeground(Theme.TEXT_SECONDARY);
        constraints.gridy++;
        form.add(label, constraints);
        constraints.gridy++;
        form.add(field, constraints);
    }

    private static String date(LocalDate date) {
        return date == null ? "" : date.toString();
    }
}