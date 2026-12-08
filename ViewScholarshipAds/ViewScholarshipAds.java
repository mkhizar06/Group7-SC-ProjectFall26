import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import Theme.Theme;

/**
 * Use case: View Scholarship Advertisement (Student).
 * Shows active scholarship ads, lets the student filter by category/program,
 * read full details, and proceed to apply.
 */
public class ViewScholarshipAds extends JPanel {

    // ---------- DB settings (change to your environment) ----------
    private static final String DB_URL  = "jdbc:mysql://localhost:3306/scholarship_db";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    // ---------- Model ----------
    public static class Scholarship {
        public final int id;
        public final String title, category, program, description, eligibility;
        public final double amount;
        public final LocalDate deadline;

        public Scholarship(int id, String title, String category, String program, String description,
                           String eligibility, double amount, LocalDate deadline) {
            this.id = id; this.title = title; this.category = category; this.program = program;
            this.description = description; this.eligibility = eligibility;
            this.amount = amount; this.deadline = deadline;
        }
    }

    // ---------- UI ----------
    private final Runnable onBack;               // null = hide Back button
    private final Consumer<Scholarship> onApply; // receives the selected scholarship
    private final JComboBox<String> cbCategory = new JComboBox<>(new String[]{"All", "Need", "Merit"});
    private final JComboBox<String> cbProgram  = new JComboBox<>(new String[]{"All", "BS", "MS/MPhil", "PhD"});
    private final JTextField txtSearch = new JTextField(15);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Title", "Category", "Program", "Amount (PKR)", "Deadline"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextArea txtDetails = new JTextArea();
    private final JButton btnApply = new JButton("Apply");
    private final JLabel lblStatus = new JLabel(" ");

    private List<Scholarship> all = new ArrayList<>();
    private List<Scholarship> shown = new ArrayList<>();

    public ViewScholarshipAds(Runnable onBack, Consumer<Scholarship> onApply) {
        // Install defaults before building the advertisement controls.
        Theme.install();
        this.onBack = onBack;
        this.onApply = onApply;
        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        buildUI();
        loadScholarships();
    }

    private void buildUI() {
        // Header + filters
        JLabel title = new JLabel("Scholarship Advertisements");
        Theme.styleHeading(title);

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
        table.setRowHeight(24);
        table.setFont(Theme.NORMAL);
        table.setRowHeight(32);
        table.setBackground(Theme.WHITE);
        table.setForeground(Theme.TEXT);
        table.setSelectionBackground(new Color(215, 235, 220));
        table.setSelectionForeground(Theme.PRIMARY);
        table.getTableHeader().setBackground(Theme.PRIMARY);
        table.getTableHeader().setForeground(Theme.WHITE);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtDetails.setEditable(false);
        txtDetails.setLineWrap(true);
        txtDetails.setWrapStyleWord(true);
        txtDetails.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        txtDetails.setBackground(Theme.WHITE);
        txtDetails.setForeground(Theme.TEXT);
        txtDetails.setFont(Theme.NORMAL);

        JScrollPane spTable = new JScrollPane(table);
        JScrollPane spDetails = new JScrollPane(txtDetails);
        spDetails.setBorder(BorderFactory.createTitledBorder("Scholarship Details"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, spTable, spDetails);
        split.setResizeWeight(0.55);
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
        btnRefresh.addActionListener(e -> loadScholarships());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showDetails();
        });
        btnApply.addActionListener(e -> onApply());
        btnBack.addActionListener(e -> { if (onBack != null) onBack.run(); });
    }

    // ---------- Data ----------
    private void loadScholarships() {
        all.clear();
        String sql = "SELECT scholarship_id, title, category, program, description, eligibility, "
                   + "amount, deadline FROM scholarship WHERE status = 'ACTIVE' "
                   + "AND deadline >= CURDATE() ORDER BY deadline";
        try (Connection c = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                all.add(new Scholarship(rs.getInt(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getString(5), rs.getString(6),
                        rs.getDouble(7), rs.getDate(8).toLocalDate()));
            }
            lblStatus.setText("Loaded " + all.size() + " active scholarship(s).");
        } catch (SQLException ex) {
            // Fallback sample data so the screen can be demoed without a database
            all.add(new Scholarship(1, "Need-Based BS Aid", "Need", "BS",
                    "Financial support for BS students facing financial hardship.",
                    "Enrolled in BS; family income below threshold; income documents required.",
                    50000, LocalDate.now().plusDays(30)));
            all.add(new Scholarship(2, "Merit Excellence Award", "Merit", "MS/MPhil",
                    "Awarded to top performing MS/MPhil students.",
                    "CGPA 3.5 or above; no active scholarship.",
                    80000, LocalDate.now().plusDays(45)));
            lblStatus.setText("Database unavailable - showing sample data. (" + ex.getMessage() + ")");
        }
        applyFilters();
    }

    private void applyFilters() {
        String cat = (String) cbCategory.getSelectedItem();
        String prog = (String) cbProgram.getSelectedItem();
        String q = txtSearch.getText().trim().toLowerCase();

        shown = new ArrayList<>();
        model.setRowCount(0);
        for (Scholarship s : all) {
            boolean ok = ("All".equals(cat) || s.category.equalsIgnoreCase(cat))
                      && ("All".equals(prog) || s.program.equalsIgnoreCase(prog))
                      && (q.isEmpty() || s.title.toLowerCase().contains(q));
            if (ok) {
                shown.add(s);
                model.addRow(new Object[]{s.title, s.category, s.program,
                        String.format("%,.0f", s.amount), s.deadline});
            }
        }
        txtDetails.setText(shown.isEmpty() ? "No scholarships match your filters." : "Select a scholarship to view details.");
        btnApply.setEnabled(false);
    }

    private void showDetails() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.size()) { btnApply.setEnabled(false); return; }
        Scholarship s = shown.get(row);
        txtDetails.setText(
                "Title: " + s.title + "\n"
              + "Category: " + s.category + "-based\n"
              + "Program: " + s.program + "\n"
              + "Amount: PKR " + String.format("%,.0f", s.amount) + "\n"
              + "Deadline: " + s.deadline + "\n\n"
              + "Description:\n" + s.description + "\n\n"
              + "Eligibility Criteria:\n" + s.eligibility + "\n\n"
              + "Note: Once a scholarship application is approved, you cannot receive any other scholarship.");
        txtDetails.setCaretPosition(0);
        btnApply.setEnabled(onApply != null && !s.deadline.isBefore(LocalDate.now()));
    }

    private void onApply() {
        int row = table.getSelectedRow();
        // Ignore the action unless a visible scholarship and navigation callback exist.
        if (row < 0 || row >= shown.size() || onApply == null) return;
        Scholarship s = shown.get(row);
        // Hand over to the next use case (Apply for Scholarship)
        onApply.accept(s);
    }

    /** Call each time the screen is displayed. */
    public void refresh() { loadScholarships(); }
}