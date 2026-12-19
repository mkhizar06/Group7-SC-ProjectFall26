package view.viewscholarship;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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

    private static final Dimension CARD_SIZE = new Dimension(258, 250);
    private static final Dimension HOVER_CARD_SIZE = new Dimension(274, 266);

    private final Runnable onBack;
    private final Consumer<ScholarshipModel> onApply;
    private final JComboBox<String> filterBy = new JComboBox<>(new String[]{
        "All scholarships", "Category: Need", "Category: Merit",
        "Program: BS", "Program: MS/MPhil", "Program: PhD"
    });
    private final JPanel cardsPanel = new JPanel(new GridBagLayout());
    private final JScrollPane cardsScroll = new JScrollPane(cardsPanel);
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
        JLabel title = new JLabel("Scholarship Advertisements");
        Theme.stylePageTitle(title);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filters.setBackground(Theme.BACKGROUND);
        Theme.styleInput(filterBy);
        filters.add(new JLabel("Filter By:"));
        filters.add(filterBy);
        JButton btnRefresh = new JButton("Refresh");
        Theme.styleButton(btnRefresh);
        filters.add(btnRefresh);

        JPanel top = new JPanel(new BorderLayout());
        top.add(title, BorderLayout.NORTH);
        top.add(filters, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        cardsPanel.setBackground(Theme.BACKGROUND);
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        cardsScroll.setBorder(BorderFactory.createEmptyBorder());
        cardsScroll.getViewport().setBackground(Theme.BACKGROUND);
        cardsScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(cardsScroll, BorderLayout.CENTER);

        JButton btnBack = new JButton("Back");
        Theme.styleQuietButton(btnBack);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        if (onBack != null) buttons.add(btnBack);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(lblStatus, BorderLayout.WEST);
        bottom.add(buttons, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        filterBy.addActionListener(e -> applyFilters());
        btnRefresh.addActionListener(e -> loadScholarships());
        btnBack.addActionListener(e -> { if (onBack != null) onBack.run(); });
    }

    // ---------- Data ----------
    private void loadScholarships() {
        shown = controller.refresh();
        lblStatus.setText(controller.getStatusMessage());
        renderScholarships();
    }

    private void applyFilters() {
        String selection = (String) filterBy.getSelectedItem();
        String category = "All";
        String program = "All";
        if (selection != null && selection.startsWith("Category: ")) {
            category = selection.substring("Category: ".length());
        } else if (selection != null && selection.startsWith("Program: ")) {
            program = selection.substring("Program: ".length());
        }
        shown = controller.setFilters(category, program, "");
        renderScholarships();
    }

    private void renderScholarships() {
        cardsPanel.removeAll();
        if (shown.isEmpty()) {
            JLabel empty = new JLabel("No scholarships match your filters.");
            Theme.styleMutedLabel(empty);
            GridBagConstraints emptyConstraints = new GridBagConstraints();
            emptyConstraints.gridx = 0;
            emptyConstraints.gridy = 0;
            emptyConstraints.gridwidth = 3;
            emptyConstraints.anchor = GridBagConstraints.NORTHWEST;
            emptyConstraints.insets = new Insets(20, 16, 20, 16);
            cardsPanel.add(empty, emptyConstraints);
        } else {
            for (int index = 0; index < shown.size(); index++) {
                GridBagConstraints constraints = new GridBagConstraints();
                constraints.gridx = index % 3;
                constraints.gridy = index / 3;
                constraints.weightx = 1;
                constraints.fill = GridBagConstraints.HORIZONTAL;
                constraints.anchor = GridBagConstraints.NORTH;
                constraints.insets = new Insets(8, 8, 8, 8);
                cardsPanel.add(createCard(shown.get(index)), constraints);
            }
        }
        GridBagConstraints filler = new GridBagConstraints();
        filler.gridx = 0;
        filler.gridy = (shown.size() + 2) / 3;
        filler.gridwidth = 3;
        filler.weighty = 1;
        filler.fill = GridBagConstraints.VERTICAL;
        cardsPanel.add(Box.createGlue(), filler);
        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private JPanel createCard(ScholarshipModel scholarship) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Theme.WHITE);
        card.setPreferredSize(CARD_SIZE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(15, 15, 13, 15)));

        JPanel content = new JPanel();
        content.setBackground(Theme.WHITE);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JTextArea title = new JTextArea(scholarship.title);
        title.setRows(Math.max(1, Math.min(3, (scholarship.title.length() + 23) / 24)));
        title.setColumns(24);
        title.setEditable(false);
        title.setFocusable(false);
        title.setLineWrap(true);
        title.setWrapStyleWord(true);
        title.setOpaque(false);
        title.setForeground(Theme.TEXT);
        title.setFont(Theme.HEADING.deriveFont(18f));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(title);
        content.add(Box.createVerticalStrut(8));

        JLabel categoryProgram = new JLabel(scholarship.category + "-based  |  " + scholarship.program);
        categoryProgram.setForeground(Theme.SECONDARY);
        categoryProgram.setFont(Theme.NORMAL.deriveFont(Font.BOLD));
        categoryProgram.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(categoryProgram);
        content.add(Box.createVerticalStrut(7));

        JTextArea dates = new JTextArea("Opens " + dateText(scholarship.openingDate)
            + "\nDeadline " + dateText(scholarship.deadline));
        dates.setRows(2);
        dates.setColumns(26);
        dates.setEditable(false);
        dates.setFocusable(false);
        dates.setLineWrap(true);
        dates.setWrapStyleWord(true);
        dates.setOpaque(false);
        dates.setForeground(Theme.MUTED);
        dates.setFont(Theme.SMALL);
        dates.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(dates);
        content.add(Box.createVerticalStrut(10));

        JTextArea preview = new JTextArea(descriptionPreview(scholarship.description));
        preview.setRows(3);
        preview.setColumns(26);
        preview.setEditable(false);
        preview.setFocusable(false);
        preview.setLineWrap(true);
        preview.setWrapStyleWord(true);
        preview.setOpaque(false);
        preview.setForeground(Theme.TEXT_SECONDARY);
        preview.setFont(Theme.NORMAL);
        preview.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(preview);

        JButton more = new JButton("More");
        Theme.styleButton(more);
        more.addActionListener(event -> showDetailsDialog(scholarship));
        JPanel action = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        action.setBackground(Theme.WHITE);
        action.add(more);

        card.add(content, BorderLayout.CENTER);
        card.add(action, BorderLayout.SOUTH);
        installHoverEffect(card);
        return card;
    }

    private void installHoverEffect(JPanel card) {
        MouseAdapter hover = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                setCardHovered(card, true);
            }

            @Override
            public void mouseExited(MouseEvent event) {
                SwingUtilities.invokeLater(() ->
                        setCardHovered(card, card.getMousePosition(true) != null));
            }
        };
        addHoverListenerToTree(card, hover);
    }

    private void addHoverListenerToTree(Component component, MouseAdapter hover) {
        component.addMouseListener(hover);
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                addHoverListenerToTree(child, hover);
            }
        }
    }

    private void setCardHovered(JPanel card, boolean hovered) {
        if (Boolean.valueOf(hovered).equals(card.getClientProperty("hovered"))) return;
        card.putClientProperty("hovered", hovered);
        card.setPreferredSize(hovered ? HOVER_CARD_SIZE : CARD_SIZE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(hovered ? Theme.PRIMARY : Theme.BORDER,
                        hovered ? 2 : 1, true),
                BorderFactory.createEmptyBorder(hovered ? 14 : 15, 15, hovered ? 12 : 13, 15)));
        cardsPanel.revalidate();
    }

    private void showDetailsDialog(ScholarshipModel scholarship) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, scholarship.title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        JPanel details = new JPanel();
        details.setBackground(Theme.WHITE);
        details.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        addDetail(details, "Title", scholarship.title);
        addDetail(details, "Category", scholarship.category + "-based");
        addDetail(details, "Program", scholarship.program);
        addDetail(details, "Opening date", dateText(scholarship.openingDate));
        addDetail(details, "Application deadline", dateText(scholarship.deadline));
        addDetail(details, "Description", scholarship.description);

        JTextArea note = new JTextArea(
                "Once a scholarship application is approved, you cannot receive any other scholarship.");
        note.setEditable(false);
        note.setLineWrap(true);
        note.setWrapStyleWord(true);
        note.setOpaque(true);
        note.setBackground(Theme.WARNING_BACKGROUND);
        note.setForeground(Theme.WARNING);
        note.setFont(Theme.SMALL);
        note.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        details.add(Box.createVerticalStrut(10));
        details.add(note);

        JScrollPane detailScroll = new JScrollPane(details);
        detailScroll.setBorder(BorderFactory.createEmptyBorder());
        detailScroll.getViewport().setBackground(Theme.WHITE);
        detailScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        JButton close = new JButton("Close");
        Theme.styleQuietButton(close);
        JButton apply = new JButton("Apply");
        Theme.styleButton(apply);
        boolean canApply = onApply != null && isApplicationOpen(scholarship);
        apply.setEnabled(canApply);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        actions.setBackground(Theme.BACKGROUND);
        actions.add(close);
        actions.add(apply);

        dialog.setLayout(new BorderLayout());
        dialog.add(detailScroll, BorderLayout.CENTER);
        dialog.add(actions, BorderLayout.SOUTH);
        close.addActionListener(event -> dialog.dispose());
        apply.addActionListener(event -> {
            if (isApplicationOpen(scholarship) && onApply != null) {
                dialog.dispose();
                onApply.accept(scholarship);
            }
        });

        dialog.setSize(560, 650);
        dialog.setMinimumSize(new Dimension(440, 460));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void addDetail(JPanel details, String label, String value) {
        JLabel fieldLabel = new JLabel(label);
        Theme.styleMutedLabel(fieldLabel);
        fieldLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        details.add(fieldLabel);
        String text = value == null ? "Not provided" : value;
        JTextArea fieldValue = new JTextArea(text);
        fieldValue.setRows(Math.max(1, (text.length() + 46) / 47));
        fieldValue.setColumns(44);
        fieldValue.setEditable(false);
        fieldValue.setFocusable(false);
        fieldValue.setLineWrap(true);
        fieldValue.setWrapStyleWord(true);
        fieldValue.setOpaque(false);
        fieldValue.setForeground(Theme.TEXT);
        fieldValue.setFont(Theme.NORMAL);
        fieldValue.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));
        fieldValue.setAlignmentX(Component.LEFT_ALIGNMENT);
        details.add(fieldValue);
        details.add(Box.createVerticalStrut(14));
    }

    private String dateText(LocalDate date) {
        return date == null ? "Not specified" : date.toString();
    }

    private String descriptionPreview(String description) {
        if (description == null || description.trim().isEmpty()) return "No description provided.";
        String normalized = description.trim();
        return normalized.length() > 125 ? normalized.substring(0, 122) + "..." : normalized;
    }

    private boolean isApplicationOpen(ScholarshipModel scholarship) {
        LocalDate today = LocalDate.now();
        if (scholarship.openingDate != null && today.isBefore(scholarship.openingDate)) {
            lblStatus.setText("Applications open on " + scholarship.openingDate + ".");
            return false;
        }
        if (scholarship.deadline == null || today.isAfter(scholarship.deadline)) {
            lblStatus.setText("The application deadline for this scholarship has passed.");
            return false;
        }
        return true;
    }

    /** Call each time the screen is displayed. */
    public void refresh() { loadScholarships(); }
}