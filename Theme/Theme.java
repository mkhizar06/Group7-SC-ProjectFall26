
package Theme;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public class Theme {

    public static final Color PRIMARY =
        new Color(23, 77, 58);

    public static final Color SECONDARY =
        new Color(35, 134, 91);

    public static final Color BACKGROUND =
        new Color(234, 243, 236);

    public static final Color WHITE =
        Color.WHITE;

    public static final Color TEXT =
        new Color(52, 74, 61);

    public static final Color BORDER =
        new Color(211, 227, 215);

    public static final Font HEADING =
        new Font("Segoe UI", Font.BOLD, 23);

    public static final Font NORMAL =
        new Font("Segoe UI", Font.PLAIN, 14);

    // Set defaults before building a screen so standard Swing controls use the palette too.
    public static void install() {
        // Shared surface and text defaults.
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Label.font", NORMAL);

        // Primary actions use the brighter green with high-contrast text.
        UIManager.put("Button.background", SECONDARY);
        UIManager.put("Button.foreground", WHITE);
        UIManager.put("Button.font", NORMAL.deriveFont(Font.BOLD));
        UIManager.put("Button.focus", BORDER);
        UIManager.put("Button.border", new EmptyBorder(10, 20, 10, 20));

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
        UIManager.put("Table.selectionBackground", new Color(215, 235, 220));
        UIManager.put("Table.selectionForeground", PRIMARY);
        UIManager.put("TableHeader.background", PRIMARY);
        UIManager.put("TableHeader.foreground", WHITE);
        UIManager.put("TableHeader.font", NORMAL.deriveFont(Font.BOLD));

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
        button.setBackground(SECONDARY);
        button.setForeground(WHITE);
        button.setFont(NORMAL.deriveFont(Font.BOLD));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
    }

    // Secondary actions use a white surface so they do not compete with primary actions.
    public static void styleQuietButton(JButton button) {
        button.setBackground(WHITE);
        button.setForeground(PRIMARY);
        button.setFont(NORMAL);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(new CompoundBorder(
            new LineBorder(BORDER),
            new EmptyBorder(9, 19, 9, 19)
        ));
    }

    // Page heading
    public static void styleHeading(JLabel label) {
        label.setFont(HEADING);
        label.setForeground(PRIMARY);
    }

    // White card
    public static void styleCard(JPanel panel) {
        panel.setBackground(WHITE);
        panel.setBorder(new CompoundBorder(
            new LineBorder(BORDER),
            new EmptyBorder(20, 20, 20, 20)
        ));
    }

    // Common input styling
    public static void styleInput(JComponent input) {
        input.setFont(NORMAL);
        input.setBackground(WHITE);
        input.setForeground(TEXT);
        input.setBorder(new CompoundBorder(
            new LineBorder(BORDER),
            new EmptyBorder(5, 7, 5, 7)
        ));
    }
}
