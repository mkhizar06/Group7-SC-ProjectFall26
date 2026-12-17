package view.viewscholarship;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;
import controller.ScholarshipController;
import model.ScholarshipModel;
import repository.ScholarshipRepository;
import Theme.Theme;

/**
 * Use case: View Scholarship Advertisement (Student).
 * Shows active scholarship ads, lets the student filter by category/program,
 * read full details, and proceed to apply.
 */
public class ScholarshipAdsView extends JPanel {

    // ---------- UI ----------
    private final Runnable onBack;               // null = hide Back button
    private final Consumer<ScholarshipModel> onApply; // receives the selected scholarship
    private final JComboBox<String> cbCategory = new JComboBox<>(new String[]{"All", "Need", "Merit"});
    private final JComboBox<String> cbProgram  = new JComboBox<>(new String[]{"All", "BS", "MS/MPhil", "PhD"});
    private final JTextField txtSearch = new JTextField(15);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Title", "Category", "Program", "Opening Date", "Deadline"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextArea txtDetails = new JTextArea();
    private final JButton btnApply = new JButton("Apply");
    private final JLabel lblStatus = new JLabel(" ");

    private final ScholarshipController controller;
    private List<ScholarshipModel> shown = List.of();

    public ScholarshipAdsView(Runnable onBack, Consumer<ScholarshipModel> onApply) {
        this(onBack, onApply, new ScholarshipController(new ScholarshipRepository()));
    }

    public ScholarshipAdsView(Runnable onBack, Consumer<ScholarshipModel> onApply,
                             ScholarshipController controller) {
        // Install defaults before building the advertisement controls.
        Theme.install();
        this.onBack = onBack;
        this.onApply = onApply;
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        buildUI();
        loadScholarships();
    }

    private void buildUI() {
        // Header + filters
        JLabel title = new JLabel("Scholarship Advertisements");
        Theme.stylePageTitle(title);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filters.setBackground(Theme.BACKGROUND);
        // Give the filter inputs and refresh action the same treatment as the forms.
        Theme.styleInput(cbCategory);
        Theme.styleInput(cbProgram);
        Theme.styleInput(txtSearch);
        filters.add(new JLabel("Category:")); filters.add(cbCategory);
        filters.add(new JLabel("Program:"));  filters.add(cbProgram);
        filters.add(new JLabel("Search:"));   filters.add(txtSearch);
        JButton btnRefresh = new JButton("Refresh");
        Theme.styleButton(btnRefresh);
        filters.add(btnRefresh);

        JPanel top = new JPanel(new BorderLayout());
        top.add(title, BorderLayout.NORTH);
        top.add(filters, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        // Table + details
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Theme.styleTable(table);
        txtDetails.setEditable(false);
        txtDetails.setLineWrap(true);
        txtDetails.setWrapStyleWord(true);
        txtDetails.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        txtDetails.setBackground(Theme.WHITE);
        txtDetails.setForeground(Theme.TEXT);
        txtDetails.setFont(Theme.NORMAL);

        JScrollPane spTable = new JScrollPane(table);
        JScrollPane spDetails = new JScrollPane(txtDetails);
        spTable.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        spDetails.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        spDetails.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER),
            BorderFactory.createTitledBorder("Scholarship Details")));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, spTable, spDetails);
        split.setResizeWeight(0.62);
        split.setDividerSize(8);
        add(split, BorderLayout.CENTER);

        // Bottom buttons
        JButton btnBack = new JButton("Back");
        // Applying is primary; returning is a secondary action.
        Theme.styleButton(btnApply);
        Theme.styleQuietButton(btnBack);
        btnApply.setEnabled(false);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        if (onBack != null) buttons.add(btnBack);
        buttons.add(btnApply);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(lblStatus, BorderLayout.WEST);
        bottom.add(buttons, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        // Events
        cbCategory.addActionListener(e -> applyFilters());
        cbProgram.addActionListener(e -> applyFilters());
        txtSearch.addActionListener(e -> applyFilters());
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
        });
        btnRefresh.addActionListener(e -> loadScholarships());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showDetails();
        });
        btnApply.addActionListener(e -> onApply());
        btnBack.addActionListener(e -> { if (onBack != null) onBack.run(); });
    }

    // ---------- Data ----------
    private void loadScholarships() {
        shown = controller.refresh();
        lblStatus.setText(controller.getStatusMessage());
        renderScholarships();
    }

    private void applyFilters() {
        String cat = (String) cbCategory.getSelectedItem();
        String prog = (String) cbProgram.getSelectedItem();
        shown = controller.setFilters(cat, prog, txtSearch.getText());
        renderScholarships();
    }

    private void renderScholarships() {
        model.setRowCount(0);
        for (ScholarshipModel scholarship : shown) {
            model.addRow(new Object[]{scholarship.title, scholarship.category, scholarship.program,
                    scholarship.openingDate, scholarship.deadline});
        }
        txtDetails.setText(shown.isEmpty() ? "No scholarships match your filters." : "Select a scholarship to view details.");
        btnApply.setEnabled(false);
    }

    private void showDetails() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.size()) { btnApply.setEnabled(false); return; }
        ScholarshipModel s = shown.get(row);
        txtDetails.setText(
                "Title: " + s.title + "\n"
              + "Category: " + s.category + "-based\n"
              + "Program: " + s.program + "\n"
              + "Opening Date: " + s.openingDate + "\n"
              + "Deadline: " + s.deadline + "\n\n"
              + "Description:\n" + s.description + "\n\n"
              + "Eligibility Criteria:\n" + s.eligibility + "\n\n"
              + "Note: Once a scholarship application is approved, you cannot receive any other scholarship.");
        txtDetails.setCaretPosition(0);

        LocalDate today = LocalDate.now();
        boolean beforeOpening = s.openingDate != null && today.isBefore(s.openingDate);
        boolean afterDeadline = s.deadline == null || today.isAfter(s.deadline);
        if (beforeOpening) {
            lblStatus.setText("Applications open on " + s.openingDate + ".");
        } else if (afterDeadline) {
            lblStatus.setText("The application deadline for this scholarship has passed.");
        } else {
            lblStatus.setText(controller.getStatusMessage());
        }
        btnApply.setEnabled(onApply != null && !beforeOpening && !afterDeadline);
    }

    private void onApply() {
        int row = table.getSelectedRow();
        // Ignore the action unless a visible scholarship and navigation callback exist.
        if (row < 0 || row >= shown.size() || onApply == null) return;
        ScholarshipModel s = shown.get(row);
        LocalDate today = LocalDate.now();
        if (s.openingDate != null && today.isBefore(s.openingDate)) {
            lblStatus.setText("Applications open on " + s.openingDate + ".");
            btnApply.setEnabled(false);
            return;
        }
        if (s.deadline == null || today.isAfter(s.deadline)) {
            lblStatus.setText("The application deadline for this scholarship has passed.");
            btnApply.setEnabled(false);
            return;
        }
        // Hand over to the next use case (Apply for Scholarship)
        onApply.accept(s);
    }

    /** Call each time the screen is displayed. */
    public void refresh() { loadScholarships(); }
}