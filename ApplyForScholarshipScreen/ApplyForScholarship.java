
import javax.swing.*;           // Provides GUI components like buttons, labels, and text fields
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;
import javax.naming.NamingException;
import javax.naming.directory.Attribute;
import javax.naming.directory.Attributes;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import Source.ScreenLauncher;
import java.awt.*;              // Provides layouts, spacing, and positioning tools
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import Theme.Theme;               // Provides colors, fonts, and styling methods for consistent look and feel

// ApplyForScholarship class creates the "Apply for Scholarship" screen
// (built from the Signup.java template: same layout, same components, same style)
public class ApplyForScholarship extends JPanel {

    private static final Color VALIDATION_ERROR = new Color(180, 30, 30);

    private static class FieldValidation {
        private final JTextComponent field;
        private final JLabel errorLabel;
        private final Predicate<String> validator;
        private final String errorMessage;
        private final Border normalBorder;
        private final Border errorBorder = new CompoundBorder(
            new LineBorder(VALIDATION_ERROR),
            new EmptyBorder(4, 6, 4, 6)
        );

        FieldValidation(JTextComponent field, JLabel errorLabel, Predicate<String> validator,
                        String errorMessage) {
            this.field = field;
            this.errorLabel = errorLabel;
            this.validator = validator;
            this.errorMessage = errorMessage;
            this.normalBorder = field.getBorder();

            field.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent event) {
                    validate();
                }

                @Override
                public void removeUpdate(DocumentEvent event) {
                    validate();
                }

                @Override
                public void changedUpdate(DocumentEvent event) {
                    validate();
                }
            });
        }

        private boolean validate() {
            boolean valid = validator.test(field.getText().trim());
            errorLabel.setText(valid ? " " : errorMessage);
            field.setBorder(valid ? normalBorder : errorBorder);
            return valid;
        }
    }

    private static class EmailValidation {
        private final JTextField field;
        private final JLabel errorLabel;
        private final Border normalBorder;
        private final Border errorBorder = new CompoundBorder(
            new LineBorder(VALIDATION_ERROR),
            new EmptyBorder(4, 6, 4, 6)
        );
        private final Map<String, Boolean> verifiedDomains = new HashMap<>();
        private final Timer debounceTimer;
        private String checkedEmail;
        private String validEmail;
        private long requestId;
        private SwingWorker<Boolean, Void> lookupWorker;

        EmailValidation(JTextField field, JLabel errorLabel) {
            this.field = field;
            this.errorLabel = errorLabel;
            this.normalBorder = field.getBorder();
            this.debounceTimer = new Timer(500, event -> startLookup());
            this.debounceTimer.setRepeats(false);

            field.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent event) {
                    validateAsEdited();
                }

                @Override
                public void removeUpdate(DocumentEvent event) {
                    validateAsEdited();
                }

                @Override
                public void changedUpdate(DocumentEvent event) {
                    validateAsEdited();
                }
            });
        }

        private void validateAsEdited() {
            String email = field.getText().trim();
            if (!isValidEmailSyntax(email)) {
                cancelLookup();
                showError(email.isEmpty() ? "Email is required." : "Enter a valid email address.");
                return;
            }

            String domain = email.substring(email.lastIndexOf('@') + 1).toLowerCase();
            if (Boolean.TRUE.equals(verifiedDomains.get(domain))) {
                validEmail = email;
                showValid();
                return;
            }

            if (email.equals(checkedEmail) && lookupWorker != null && !lookupWorker.isDone()) {
                showChecking("Checking domain...");
                return;
            }

            if (!email.equals(checkedEmail) && lookupWorker != null) {
                lookupWorker.cancel(true);
                lookupWorker = null;
            }
            checkedEmail = email;
            validEmail = null;
            showChecking("Checking domain...");
            debounceTimer.restart();
        }

        private boolean validateForSubmit() {
            String email = field.getText().trim();
            if (!isValidEmailSyntax(email)) {
                showError(email.isEmpty() ? "Email is required." : "Enter a valid email address.");
                return false;
            }

            String domain = email.substring(email.lastIndexOf('@') + 1).toLowerCase();
            if (Boolean.TRUE.equals(verifiedDomains.get(domain)) || email.equals(validEmail)) {
                showValid();
                return true;
            }

            if (!email.equals(checkedEmail) || lookupWorker == null || lookupWorker.isDone()) {
                checkedEmail = email;
                validEmail = null;
                debounceTimer.stop();
                startLookup();
            }
            showChecking("Checking the email domain. Please wait, then submit again.");
            return false;
        }

        private void startLookup() {
            String email = checkedEmail;
            if (email == null || !email.equals(field.getText().trim())) return;

            String domain = email.substring(email.lastIndexOf('@') + 1).toLowerCase();
            long currentRequest = ++requestId;
            lookupWorker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() {
                    return domainExists(domain);
                }

                @Override
                protected void done() {
                    if (isCancelled() || currentRequest != requestId) return;
                    lookupWorker = null;
                    if (!email.equals(field.getText().trim())) return;

                    boolean exists;
                    try {
                        exists = get();
                    } catch (Exception exception) {
                        exists = false;
                    }

                    if (exists) {
                        verifiedDomains.put(domain, true);
                        validEmail = email;
                        showValid();
                    } else {
                        validEmail = null;
                        showError("Email domain could not be found. Check its spelling or connection.");
                    }
                }
            };
            lookupWorker.execute();
        }

        private void cancelLookup() {
            debounceTimer.stop();
            requestId++;
            if (lookupWorker != null) lookupWorker.cancel(true);
            lookupWorker = null;
            checkedEmail = null;
            validEmail = null;
        }

        private void showChecking(String message) {
            errorLabel.setForeground(Theme.TEXT);
            errorLabel.setText(message);
            field.setBorder(normalBorder);
        }

        private void showValid() {
            errorLabel.setForeground(Theme.SECONDARY);
            errorLabel.setText("Email domain verified.");
            field.setBorder(normalBorder);
        }

        private void showError(String message) {
            errorLabel.setForeground(VALIDATION_ERROR);
            errorLabel.setText(message);
            field.setBorder(errorBorder);
        }
    }

    public ApplyForScholarship() {
        this(null, null, () -> {});
    }

    public ApplyForScholarship(String applicantName, String registrationNumber) {
        this(applicantName, registrationNumber, () -> {});
    }

    public ApplyForScholarship(String applicantName, String registrationNumber, Runnable onBack) {
        this(applicantName, registrationNumber, null, null, onBack);
    }

    public ApplyForScholarship(String applicantName, String registrationNumber,
                               String scholarshipCategory, String scholarshipTitle, Runnable onBack) {
        // Install defaults before creating the application form controls.
        Theme.install();
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);

        // Heading at the top of the window
        JLabel heading = new JLabel("Apply for Scholarship", SwingConstants.CENTER);
        Theme.styleHeading(heading);
        heading.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        // Creates a panel to hold all form components
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout()); // Arranges components in rows and columns
        Theme.styleCard(formPanel);

        // Controls the position and spacing of components in the form
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10); // Adds space around components
        gbc.fill = GridBagConstraints.HORIZONTAL; // Allows components to expand horizontally


        // Program Category

        // ---------- Scholarship category (radio buttons, like Gender in Signup) ----------
        JLabel categoryLabel = new JLabel("Scholarship Category:");
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(categoryLabel, gbc);

        JPanel categoryPanel = new JPanel();
        JRadioButton needButton = new JRadioButton("Need Based");
        JRadioButton meritButton = new JRadioButton("Merit Based");
        // Opaque radio buttons reveal the themed background behind each option.
        needButton.setOpaque(true);
        meritButton.setOpaque(true);
        ButtonGroup categoryGroup = new ButtonGroup(); // Only one can be selected
        categoryGroup.add(needButton);
        categoryGroup.add(meritButton);
        categoryPanel.add(needButton);
        categoryPanel.add(meritButton);
        gbc.gridx = 1;
        formPanel.add(categoryPanel, gbc);
        JLabel categoryError = createErrorLabel();
        gbc.gridx = 2;
        formPanel.add(categoryError, gbc);

        // ---------- Scholarship list (changes with category) ----------
        JLabel scholarshipLabel = new JLabel("Scholarship:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(scholarshipLabel, gbc);

        JComboBox<String> scholarshipBox = new JComboBox<String>();
        // Match the scholarship selector to the other form inputs.
        Theme.styleInput(scholarshipBox);
        gbc.gridx = 1;
        formPanel.add(scholarshipBox, gbc);
        JLabel scholarshipError = createErrorLabel();
        gbc.gridx = 2;
        formPanel.add(scholarshipError, gbc);
        scholarshipBox.setFont(Theme.NORMAL);
        scholarshipBox.setBackground(Theme.WHITE);
        scholarshipBox.setForeground(Theme.TEXT);

        // Need-based applicants select an income bracket instead of typing an amount.
        JLabel incomeLabel = new JLabel("Monthly Family Income (PKR):");
        JComboBox<String> incomeRangeBox = new JComboBox<>(new String[]{
            "Select an income range",
            "PKR 0 - 30,000",
            "PKR 30,001 - 60,000",
            "PKR 60,001 - 100,000",
            "PKR 100,001 - 150,000",
            "Above PKR 150,000"
        });
        Theme.styleInput(incomeRangeBox);
        JLabel incomeError = createErrorLabel();
        Border incomeBorder = incomeRangeBox.getBorder();
        Runnable validateIncomeSelection = () -> {
            boolean valid = !needButton.isSelected() || incomeRangeBox.getSelectedIndex() > 0;
            incomeError.setText(valid ? " " : "Select an income range.");
            incomeRangeBox.setBorder(valid ? incomeBorder : new LineBorder(VALIDATION_ERROR));
        };
        Runnable updateIncomeVisibility = () -> {
            boolean visible = needButton.isSelected();
            incomeLabel.setVisible(visible);
            incomeRangeBox.setVisible(visible);
            incomeError.setVisible(visible);
            if (!visible) {
                incomeError.setText(" ");
                incomeRangeBox.setBorder(incomeBorder);
            }
            formPanel.revalidate();
            formPanel.repaint();
        };

        Border categoryBorder = categoryPanel.getBorder();
        Border scholarshipBorder = scholarshipBox.getBorder();
        Runnable validateSelections = () -> {
            boolean categorySelected = categoryGroup.getSelection() != null;
            boolean scholarshipSelected = scholarshipBox.getSelectedItem() != null;
            categoryError.setText(categorySelected ? " " : "Select a category.");
            categoryPanel.setBorder(categorySelected ? categoryBorder : new LineBorder(VALIDATION_ERROR));
            scholarshipError.setText(scholarshipSelected ? " " : "Select a scholarship.");
            scholarshipBox.setBorder(scholarshipSelected ? scholarshipBorder : new LineBorder(VALIDATION_ERROR));
        };

        // Shows the eligibility criteria of the selected scholarship
        JLabel criteriaLabel = new JLabel(" ");
        criteriaLabel.setForeground(Theme.SECONDARY);
        gbc.gridx = 1;
        gbc.gridy = 2;
        formPanel.add(criteriaLabel, gbc);

        // Fills the combo box when a category is chosen
        needButton.addActionListener(e -> {
            scholarshipBox.removeAllItems();
            scholarshipBox.addItem("Need Based Financial Aid");
            scholarshipBox.addItem("Zakat Fund Scholarship");
            criteriaLabel.setText("Eligibility: monthly family income up to PKR 60,000");
            updateIncomeVisibility.run();
            validateSelections.run();
        });
        meritButton.addActionListener(e -> {
            scholarshipBox.removeAllItems();
            scholarshipBox.addItem("Rector Merit Scholarship (BS)");
            scholarshipBox.addItem("MS Research Excellence (MS)");
            criteriaLabel.setText("Eligibility: CGPA of at least 3.5");
            updateIncomeVisibility.run();
            validateSelections.run();
        });
        scholarshipBox.addActionListener(e -> validateSelections.run());
        incomeRangeBox.addActionListener(e -> validateIncomeSelection.run());
        needButton.doClick();
        if (scholarshipTitle != null) {
            if ("Merit".equalsIgnoreCase(scholarshipCategory)) {
                meritButton.doClick();
            }
            scholarshipBox.removeAllItems();
            scholarshipBox.addItem(scholarshipTitle);
            scholarshipBox.setSelectedIndex(0);
        }

        // ---------- Student information ----------
        List<FieldValidation> fieldValidations = new ArrayList<>();
        JLabel nameLabel = new JLabel("Name:");
        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(nameLabel, gbc);
        JTextField nameField = new JTextField(applicantName == null ? "" : applicantName, 20);
        Theme.styleInput(nameField);
        nameField.setEditable(applicantName == null);
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);
        fieldValidations.add(addFieldValidation(formPanel, gbc, nameField,
            "Name is required.", value -> !value.isEmpty()));

        JLabel regLabel = new JLabel("Registration No:");
        gbc.gridx = 0;
        gbc.gridy = 4;
        formPanel.add(regLabel, gbc);
        JTextField regField = new JTextField(registrationNumber == null ? "" : registrationNumber, 20);
        Theme.styleInput(regField);
        regField.setEditable(registrationNumber == null);
        gbc.gridx = 1;
        formPanel.add(regField, gbc);
        fieldValidations.add(addFieldValidation(formPanel, gbc, regField,
            "Registration number is required.", value -> !value.isEmpty()));

        JLabel emailLabel = new JLabel("Email:");
        gbc.gridx = 0;
        gbc.gridy = 5;
        formPanel.add(emailLabel, gbc);
        JTextField emailField = new JTextField(20);
        Theme.styleInput(emailField);
        gbc.gridx = 1;
        formPanel.add(emailField, gbc);
        EmailValidation emailValidation = addEmailValidation(formPanel, gbc, emailField);

        JLabel phoneLabel = new JLabel("Phone Number:");
        gbc.gridx = 0;
        gbc.gridy = 6;
        formPanel.add(phoneLabel, gbc);
        JTextField phoneField = new JTextField(20);
        Theme.styleInput(phoneField);
        gbc.gridx = 1;
        formPanel.add(phoneField, gbc);
        fieldValidations.add(addFieldValidation(formPanel, gbc, phoneField,
            "Use 03XXXXXXXXX or +92/0092 3XXXXXXXXX format.", ApplyForScholarship::isValidPhone));

        JLabel cgpaLabel = new JLabel("Current CGPA:");
        gbc.gridx = 0;
        gbc.gridy = 7;
        formPanel.add(cgpaLabel, gbc);
        JTextField cgpaField = new JTextField(20);
        Theme.styleInput(cgpaField);
        gbc.gridx = 1;
        formPanel.add(cgpaField, gbc);
        fieldValidations.add(addFieldValidation(formPanel, gbc, cgpaField,
            "Enter a number from 0 to 4.", ApplyForScholarship::isValidCgpa));

        gbc.gridx = 0;
        gbc.gridy = 8;
        formPanel.add(incomeLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(incomeRangeBox, gbc);
        gbc.gridx = 2;
        formPanel.add(incomeError, gbc);

        // Larger text area for the statement (same as Address in Signup)
        JLabel statementLabel = new JLabel("Statement of Purpose:");
        gbc.gridx = 0;
        gbc.gridy = 9;
        formPanel.add(statementLabel, gbc);
        JTextArea statementArea = new JTextArea(4, 20);
        statementArea.setLineWrap(true);
        statementArea.setWrapStyleWord(true);
        Theme.styleInput(statementArea);
        JScrollPane statementScroll = new JScrollPane(statementArea);
        gbc.gridx = 1;
        formPanel.add(statementScroll, gbc);
        fieldValidations.add(addFieldValidation(formPanel, gbc, statementArea,
            "Statement of purpose is required.", value -> !value.isEmpty()));

        // ---------- Documents ----------
        JLabel docsLabel = new JLabel("Documents (PDF, DOCX, JPG, PNG):");
        gbc.gridx = 0;
        gbc.gridy = 10;
        formPanel.add(docsLabel, gbc);

        DefaultListModel<String> docsModel = new DefaultListModel<String>();
        JList<String> docsList = new JList<String>(docsModel);
        // Keep uploaded document names readable against the card surface.
        Theme.styleInput(docsList);
        JScrollPane docsScroll = new JScrollPane(docsList);
        docsScroll.setPreferredSize(new Dimension(250, 60));
        gbc.gridx = 1;
        formPanel.add(docsScroll, gbc);
        JLabel docsError = createErrorLabel();
        gbc.gridx = 2;
        formPanel.add(docsError, gbc);
        Border docsBorder = docsScroll.getBorder();

        JButton uploadButton = new JButton("Upload Documents...");
        // Treat upload as a primary form action.
        Theme.styleButton(uploadButton);
        gbc.gridx = 1;
        gbc.gridy = 11;
        formPanel.add(uploadButton, gbc);

        // Runs when the Upload button is clicked
        uploadButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser(); // Standard file-open dialog
            chooser.setMultiSelectionEnabled(true);
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                boolean unsupportedFile = false;
                for (File f : chooser.getSelectedFiles()) {
                    String n = f.getName().toLowerCase();
                    if (n.endsWith(".pdf") || n.endsWith(".docx") || n.endsWith(".jpg")
                            || n.endsWith(".jpeg") || n.endsWith(".png")) {
                        docsModel.addElement(f.getName());
                    } else {
                        unsupportedFile = true;
                        JOptionPane.showMessageDialog(this, "Unsupported file type: " + f.getName());
                    }
                }
                if (unsupportedFile) {
                    docsError.setText("Use PDF, DOCX, JPG, or PNG files.");
                    docsScroll.setBorder(new LineBorder(VALIDATION_ERROR));
                } else if (!docsModel.isEmpty()) {
                    docsError.setText(" ");
                    docsScroll.setBorder(docsBorder);
                }
            }
        });

        // Adds the complete form to the center of the window
        add(formPanel, BorderLayout.CENTER);

        // ---------- Buttons at the bottom ----------
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton saveButton = new JButton("Save Progress");
        JButton submitButton = new JButton("Submit Application");
        JButton backButton = new JButton("Back");
        buttonPanel.add(saveButton);
        buttonPanel.add(submitButton);
        buttonPanel.add(backButton);
        // Submission is primary; save and back remain quieter secondary actions.
        Theme.styleButton(submitButton);
        Theme.styleQuietButton(saveButton);
        Theme.styleQuietButton(backButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // Runs when Save Progress is clicked
        saveButton.addActionListener(e ->
            JOptionPane.showMessageDialog(this, "Progress saved.")
        );

        // Runs when Back is clicked: returns to the welcome screen
        backButton.addActionListener(e -> onBack.run());

        // Runs when the Submit button is clicked
        submitButton.addActionListener(e -> {

            // Recheck every field on submit, including required fields never edited.
            boolean valid = true;
            Component firstInvalidField = null;
            for (FieldValidation validation : fieldValidations) {
                if (!validation.validate()) {
                    valid = false;
                    if (firstInvalidField == null) firstInvalidField = validation.field;
                }
            }
            if (!emailValidation.validateForSubmit()) {
                valid = false;
                if (firstInvalidField == null) firstInvalidField = emailField;
            }

            boolean categorySelected = categoryGroup.getSelection() != null;
            boolean scholarshipSelected = scholarshipBox.getSelectedItem() != null;
            validateSelections.run();
            if (!categorySelected || !scholarshipSelected) {
                valid = false;
                if (firstInvalidField == null) {
                    firstInvalidField = categorySelected ? scholarshipBox : needButton;
                }
            }

            if (needButton.isSelected() && incomeRangeBox.getSelectedIndex() == 0) {
                validateIncomeSelection.run();
                valid = false;
                if (firstInvalidField == null) firstInvalidField = incomeRangeBox;
            }

            if (docsModel.isEmpty()) {
                docsError.setText("Upload at least one supported document.");
                docsScroll.setBorder(new LineBorder(VALIDATION_ERROR));
                valid = false;
            } else {
                docsError.setText(" ");
                docsScroll.setBorder(docsBorder);
            }

            if (!valid) {
                if (firstInvalidField != null) firstInvalidField.requestFocusInWindow();
                return;
            }

            // Shows a confirmation message with a tracking ID
            String trackingId = "SCH-" + (1000 + (int) (Math.random() * 9000));
            JOptionPane.showMessageDialog(
                this,
                "Application submitted for " + nameField.getText()
                + "\nTracking ID: " + trackingId
            );
        });
    }

    private static JLabel createErrorLabel() {
        JLabel label = new JLabel(" ");
        label.setForeground(VALIDATION_ERROR);
        label.setFont(Theme.NORMAL.deriveFont(12f));
        label.setPreferredSize(new Dimension(260, 18));
        return label;
    }

    private static FieldValidation addFieldValidation(JPanel formPanel, GridBagConstraints gbc,
                                                       JTextComponent field, String errorMessage,
                                                       Predicate<String> validator) {
        JLabel errorLabel = createErrorLabel();
        gbc.gridx = 2;
        formPanel.add(errorLabel, gbc);
        return new FieldValidation(field, errorLabel, validator, errorMessage);
    }

    private static EmailValidation addEmailValidation(JPanel formPanel, GridBagConstraints gbc,
                                                       JTextField field) {
        JLabel errorLabel = createErrorLabel();
        gbc.gridx = 2;
        formPanel.add(errorLabel, gbc);
        return new EmailValidation(field, errorLabel);
    }

    private static boolean isValidEmailSyntax(String value) {
        return value.matches("^[A-Za-z0-9+_.-]+@(?=.{1,253}$)(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?$");
    }

    // Resolve mail and address records off the event thread so typing stays responsive.
    private static boolean domainExists(String domain) {
        Hashtable<String, String> environment = new Hashtable<>();
        environment.put("java.naming.factory.initial", "com.sun.jndi.dns.DnsContextFactory");
        environment.put("com.sun.jndi.dns.timeout.initial", "1500");
        environment.put("com.sun.jndi.dns.timeout.retries", "1");

        DirContext context = null;
        try {
            context = new InitialDirContext(environment);
            for (String recordType : new String[]{"MX", "A", "AAAA"}) {
                try {
                    Attributes records = context.getAttributes(domain, new String[]{recordType});
                    Attribute record = records.get(recordType);
                    if (record != null && record.size() > 0) return true;
                } catch (NamingException ignored) {
                    // A domain may have one record type without the others.
                }
            }
        } catch (NamingException exception) {
            return false;
        } finally {
            if (context != null) {
                try {
                    context.close();
                } catch (NamingException ignored) {
                    // Closing a DNS context does not affect the validation result.
                }
            }
        }
        return false;
    }

    private static boolean isValidPhone(String value) {
        // Accept Pakistani mobile numbers in national or international form.
        String normalized = value.replaceAll("[\\s()-]", "");
        return normalized.matches("(?:03[0-9]{9}|\\+923[0-9]{9}|00923[0-9]{9})");
    }

    private static boolean isValidCgpa(String value) {
        try {
            double cgpa = Double.parseDouble(value);
            return Double.isFinite(cgpa) && cgpa >= 0 && cgpa <= 4.0;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

        public static void main(String[] args)
        {
            ScreenLauncher.show("Apply for Scholarship",
            new ApplyForScholarship("Demo Student", "04072413008", () -> System.exit(0)));
        }
}

