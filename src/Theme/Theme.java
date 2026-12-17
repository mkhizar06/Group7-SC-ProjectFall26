
package Theme;

import java.awt.*;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.JTableHeader;

public class Theme {

    public static final Color PRIMARY =
        new Color(20, 69, 47);

    public static final Color SECONDARY =
        new Color(30, 96, 66);

    public static final Color DEEP =
        new Color(14, 49, 33);

    public static final Color BACKGROUND =
        new Color(245, 247, 246);

    public static final Color SUBTLE =
        new Color(237, 242, 238);

    public static final Color SELECTED =
        new Color(215, 235, 220);

    public static final Color WHITE =
        Color.WHITE;

    public static final Color TEXT =
        new Color(16, 26, 20);

    public static final Color TEXT_SECONDARY =
        new Color(57, 72, 63);

    public static final Color MUTED =
        new Color(88, 105, 94);

    public static final Color FAINT =
        new Color(111, 128, 117);

    public static final Color BORDER =
        new Color(220, 226, 222);

    public static final Color SOFT_BORDER =
        new Color(230, 235, 232);

    public static final Color SUCCESS =
        new Color(22, 101, 52);

    public static final Color SUCCESS_BACKGROUND =
        new Color(238, 247, 241);

    public static final Color WARNING =
        new Color(154, 91, 4);

    public static final Color WARNING_BACKGROUND =
        new Color(252, 246, 234);

    public static final Color ERROR =
        new Color(180, 30, 30);

    public static final Color ERROR_BACKGROUND =
        new Color(253, 241, 241);

    public static final Font HEADING =
        new Font(Font.SANS_SERIF, Font.BOLD, 24);

    public static final Font DISPLAY =
        new Font(Font.SANS_SERIF, Font.BOLD, 26);

    public static final Font NORMAL =
        new Font(Font.SANS_SERIF, Font.PLAIN, 14);

    public static final Font SMALL =
        new Font(Font.SANS_SERIF, Font.PLAIN, 12);

    // Set defaults before building a screen so standard Swing controls use the palette too.
    public static void install() {
        // Shared surface and text defaults.
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Label.font", NORMAL);
        UIManager.put("Component.focusColor", PRIMARY);
        UIManager.put("Component.borderColor", BORDER);

        // Primary actions use the brighter green with high-contrast text.
        UIManager.put("Button.background", SECONDARY);
        UIManager.put("Button.foreground", WHITE);
        UIManager.put("Button.font", NORMAL.deriveFont(Font.BOLD));
        UIManager.put("Button.focus", PRIMARY);
        UIManager.put("Button.border", new EmptyBorder(9, 16, 9, 16));

        // Form controls share white surfaces and readable text/caret colors.
        UIManager.put("TextField.background", WHITE);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.font", NORMAL);
        UIManager.put("TextField.caretForeground", PRIMARY);
        UIManager.put("PasswordField.background", WHITE);
        UIManager.put("PasswordField.foreground", TEXT);
        UIManager.put("PasswordField.font", NORMAL);
        UIManager.put("PasswordField.caretForeground", PRIMARY);
        UIManager.put("TextArea.background", WHITE);
        UIManager.put("TextArea.foreground", TEXT);
        UIManager.put("TextArea.font", NORMAL);
        UIManager.put("TextArea.caretForeground", PRIMARY);
        UIManager.put("TextComponent.selectionBackground", SELECTED);
        UIManager.put("TextComponent.selectionForeground", PRIMARY);

        // Selection controls stay visually integrated with the page background.
        UIManager.put("ComboBox.background", WHITE);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("ComboBox.font", NORMAL);
        UIManager.put("CheckBox.background", BACKGROUND);
        UIManager.put("CheckBox.foreground", TEXT);
        UIManager.put("CheckBox.font", NORMAL);
        UIManager.put("RadioButton.background", BACKGROUND);
        UIManager.put("RadioButton.foreground", TEXT);
        UIManager.put("RadioButton.font", NORMAL);

        // Data views, lists, and dialogs use the same palette as the forms.
        UIManager.put("Table.background", WHITE);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.font", NORMAL);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("Table.selectionBackground", SELECTED);
        UIManager.put("Table.selectionForeground", PRIMARY);
        UIManager.put("TableHeader.background", PRIMARY);
        UIManager.put("TableHeader.foreground", WHITE);
        UIManager.put("TableHeader.font", SMALL.deriveFont(Font.BOLD));
        UIManager.put("Table.gridColor", SOFT_BORDER);
        UIManager.put("Table.rowHeight", 36);

        UIManager.put("List.background", WHITE);
        UIManager.put("List.foreground", TEXT);
        UIManager.put("List.font", NORMAL);
        UIManager.put("ScrollPane.background", BACKGROUND);
        UIManager.put("TitledBorder.titleColor", PRIMARY);
        UIManager.put("OptionPane.background", BACKGROUND);
        UIManager.put("OptionPane.messageForeground", TEXT);
    }

    // Green button
    public static void styleButton(JButton button) {
        button.setBackground(PRIMARY);
        button.setForeground(WHITE);
        button.setFont(NORMAL.deriveFont(Font.BOLD));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(new CompoundBorder(
            new LineBorder(PRIMARY, 1, true),
            new EmptyBorder(8, 15, 8, 15)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // Secondary actions use a white surface so they do not compete with primary actions.
    public static void styleQuietButton(JButton button) {
        button.setBackground(WHITE);
        button.setForeground(PRIMARY);
        button.setFont(NORMAL);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(new CompoundBorder(
            new LineBorder(BORDER, 1, true),
            new EmptyBorder(7, 14, 7, 14)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void styleNavigationButton(AbstractButton button, boolean selected) {
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(NORMAL.deriveFont(Font.PLAIN));
        button.setForeground(selected ? PRIMARY : TEXT_SECONDARY);
        button.setBackground(selected ? SELECTED : WHITE);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(new CompoundBorder(
            selected ? new LineBorder(new Color(196, 218, 203), 1, true)
                    : new LineBorder(WHITE, 1, true),
            new EmptyBorder(9, 12, 9, 12)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // Page heading
    public static void styleHeading(JLabel label) {
        label.setFont(HEADING);
        label.setForeground(PRIMARY);
    }

    public static void stylePageTitle(JLabel label) {
        label.setFont(DISPLAY);
        label.setForeground(TEXT);
    }

    public static void styleMutedLabel(JLabel label) {
        label.setFont(SMALL);
        label.setForeground(MUTED);
    }

    // White card
    public static void styleCard(JPanel panel) {
        panel.setBackground(WHITE);
        panel.setBorder(new CompoundBorder(
            new LineBorder(BORDER, 1, true),
            new EmptyBorder(20, 20, 20, 20)
        ));
    }

    // Common input styling
    public static void styleInput(JComponent input) {
        input.setFont(NORMAL);
        input.setBackground(WHITE);
        input.setForeground(TEXT);
        input.setBorder(new CompoundBorder(
            new LineBorder(BORDER, 1, true),
            new EmptyBorder(5, 7, 5, 7)
        ));
    }

    public static void styleTable(JTable table) {
        table.setFillsViewportHeight(true);
        table.setRowHeight(36);
        table.setFont(NORMAL);
        table.setForeground(TEXT_SECONDARY);
        table.setBackground(WHITE);
        table.setSelectionBackground(SELECTED);
        table.setSelectionForeground(PRIMARY);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        styleTableHeader(table.getTableHeader());
    }

    public static void styleTableHeader(JTableHeader header) {
        header.setBackground(PRIMARY);
        header.setForeground(WHITE);
        header.setFont(SMALL.deriveFont(Font.BOLD));
        header.setPreferredSize(new Dimension(0, 38));
    }

    public static JComponent createBrandMark(int size) {
        return new JComponent() {
            {
                setPreferredSize(new Dimension(size, size));
                setMinimumSize(new Dimension(size, size));
            }

            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                double scale = size / 32.0;
                g.scale(scale, scale);
                g.setColor(PRIMARY);
                g.fillRoundRect(0, 0, 32, 32, 7, 7);
                g.setColor(WHITE);
                g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND));
                Path2D roof = new Path2D.Double();
                roof.moveTo(7.5, 12.25);
                roof.lineTo(16, 7.5);
                roof.lineTo(24.5, 12.25);
                roof.moveTo(7.5, 13.75);
                roof.lineTo(24.5, 13.75);
                g.draw(roof);
                for (int x : new int[]{10, 16, 22}) {
                    g.draw(new Line2D.Double(x, 14, x, 22.5));
                }
                g.setStroke(new BasicStroke(1.75f, BasicStroke.CAP_ROUND,
                        BasicStroke.JOIN_ROUND));
                g.draw(new Line2D.Double(8.5, 23.25, 23.5, 23.25));
                g.dispose();
            }
        };
    }
}
