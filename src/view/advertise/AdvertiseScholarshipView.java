package view.advertise;

import model.advertise.ScholarshipAdvertisementModel;
import javax.swing.*;
import java.awt.*;
import view.shared.CalendarDatePickerView;

// Input screen for the Advertise Scholarships use case
public class AdvertiseScholarshipView extends JFrame {
    public interface SubmitListener {
        /** View-to-Controller callback: submits one validated Model and returns an operation error, if any. */
        String publish(ScholarshipAdvertisementModel advertisement);
    }

    private final JTextField titleField = new JTextField(20);
    private final JComboBox<String> categoryBox =
        new JComboBox<>(new String[]{"Select category", "Merit-Based", "Need-Based"});
    private final JComboBox<String> programBox =
        new JComboBox<>(new String[]{"Select program", "BS", "MPhil", "MS", "PhD"});
    private final JTextArea descriptionArea = new JTextArea(4, 20);
    private final CalendarDatePickerView openingDatePicker = new CalendarDatePickerView();
    private final CalendarDatePickerView deadlineDatePicker = new CalendarDatePickerView();
    private final SubmitListener submitListener;

    /** View constructor: builds the advertisement form and connects its submit event to the controller. */
    public AdvertiseScholarshipView(SubmitListener submitListener) {
        this.submitListener = submitListener;
        setTitle("Advertise Scholarship");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel heading = new JLabel("Advertise a Scholarship", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setBorder(BorderFactory.createEmptyBorder(18, 10, 12, 10));
        add(heading, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Scholarship Title (max "
            + ScholarshipAdvertisementModel.MAX_TITLE_LENGTH + " characters):"), gbc);
        gbc.gridx = 1;
        formPanel.add(titleField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1;
        formPanel.add(categoryBox, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Program:"), gbc);
        gbc.gridx = 1;
        formPanel.add(programBox, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("Description (max "
            + ScholarshipAdvertisementModel.MAX_DESCRIPTION_LENGTH + " characters):"), gbc);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        gbc.gridx = 1;
        formPanel.add(new JScrollPane(descriptionArea), gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(new JLabel("Opening Date:"), gbc);
        gbc.gridx = 1;
        formPanel.add(openingDatePicker, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        formPanel.add(new JLabel("Deadline:"), gbc);
        gbc.gridx = 1;
        formPanel.add(deadlineDatePicker, gbc);

        JButton submitButton = new JButton("Submit Advertisement");
        gbc.gridx = 1;
        gbc.gridy = 6;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(submitButton, gbc);

        // View event handler: forwards every submit through one validation-and-handoff function.
        submitButton.addActionListener(e -> submitAdvertisement());

        add(new JScrollPane(formPanel), BorderLayout.CENTER);
        setVisible(true);
    }

    /**
     * View submission boundary: reads the form, creates its Model, then calls the Controller.
     * The Controller validates and persists it; this View only presents the result.
     */
    private void submitAdvertisement() {
        String category = categoryBox.getSelectedIndex() == 0
            ? null
            : (String) categoryBox.getSelectedItem();
        String program = programBox.getSelectedIndex() == 0
            ? null
            : (String) programBox.getSelectedItem();
        ScholarshipAdvertisementModel advertisement = new ScholarshipAdvertisementModel(
            titleField.getText(),
            category,
            program,
            descriptionArea.getText(),
            openingDatePicker.getDate(),
            deadlineDatePicker.getDate()
        );
        String error = submitListener.publish(advertisement);
        if (!error.isEmpty()) {
            JOptionPane.showMessageDialog(this, error, "Invalid advertisement",
                JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Advertisement posted successfully");
            dispose();
        }
    }
}
