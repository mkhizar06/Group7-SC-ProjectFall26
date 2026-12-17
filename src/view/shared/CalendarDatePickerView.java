package view.shared;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

public class CalendarDatePickerView extends JPanel {
    private static final DateTimeFormatter DISPLAY_FORMAT =
        DateTimeFormatter.ofPattern("MMM d, yyyy");

    private LocalDate selectedDate;
    private final JButton dateButton;
    private Runnable onDateChanged;

    /** View constructor: creates the calendar control used to enter and display a date. */
    public CalendarDatePickerView() {
        super(new BorderLayout(4, 0));
        dateButton = new JButton("Select date");
        // View event handler: opens the date dialog and forwards a chosen date to the control state.
        dateButton.addActionListener(e -> {
            LocalDate date = chooseDate(this, selectedDate);
            if (date != null) {
                setDate(date);
            }
        });
        JButton clearButton = new JButton("Clear");
        // View event handler: clears the selected date and notifies the owning form.
        clearButton.addActionListener(e -> setDate(null));
        add(dateButton, BorderLayout.CENTER);
        add(clearButton, BorderLayout.EAST);
    }

    /** View query: returns the date currently selected by the user. */
    public LocalDate getDate() {
        return selectedDate;
    }

    /** View update: changes the displayed date and notifies the form when the value changes. */
    public void setDate(LocalDate date) {
        selectedDate = date;
        dateButton.setText(date == null ? "Select date" : date.format(DISPLAY_FORMAT));
        if (onDateChanged != null) {
            onDateChanged.run();
        }
    }

    /** View configuration: registers the callback that refreshes the form after a date change. */
    public void setOnDateChanged(Runnable listener) {
        onDateChanged = listener;
    }

    /** View helper: displays a calendar dialog and returns the selected date, or null on cancel. */
    private static LocalDate chooseDate(Component parent, LocalDate initialDate) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, "Select a date", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        LocalDate initial = initialDate == null ? LocalDate.now() : initialDate;
        YearMonth[] displayedMonth = {YearMonth.from(initial)};
        LocalDate[] result = {null};
        JPanel calendar = new JPanel(new BorderLayout(6, 6));

        Runnable[] renderCalendar = new Runnable[1];
        renderCalendar[0] = () -> {
            calendar.removeAll();
            JPanel monthNavigation = new JPanel(new BorderLayout());
            JButton previousMonth = new JButton("<");
            JButton nextMonth = new JButton(">");
            JLabel monthLabel = new JLabel(
                displayedMonth[0].format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                SwingConstants.CENTER
            );
            // View event handler: moves the calendar to the previous month and redraws its days.
            previousMonth.addActionListener(e -> {
                displayedMonth[0] = displayedMonth[0].minusMonths(1);
                renderCalendar[0].run();
            });
            // View event handler: moves the calendar to the next month and redraws its days.
            nextMonth.addActionListener(e -> {
                displayedMonth[0] = displayedMonth[0].plusMonths(1);
                renderCalendar[0].run();
            });
            monthNavigation.add(previousMonth, BorderLayout.WEST);
            monthNavigation.add(monthLabel, BorderLayout.CENTER);
            monthNavigation.add(nextMonth, BorderLayout.EAST);
            calendar.add(monthNavigation, BorderLayout.NORTH);

            JPanel daysPanel = new JPanel(new GridLayout(0, 7, 3, 3));
            for (String day : new String[]{"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"}) {
                daysPanel.add(new JLabel(day, SwingConstants.CENTER));
            }

            YearMonth month = displayedMonth[0];
            int leadingDays = month.atDay(1).getDayOfWeek().getValue() - 1;
            for (int i = 0; i < leadingDays; i++) {
                daysPanel.add(new JLabel(""));
            }
            for (int day = 1; day <= month.lengthOfMonth(); day++) {
                LocalDate date = month.atDay(day);
                JButton dayButton = new JButton(Integer.toString(day));
                // View event handler: returns the selected day to the date picker.
                dayButton.addActionListener(e -> {
                    result[0] = date;
                    dialog.dispose();
                });
                daysPanel.add(dayButton);
            }
            calendar.add(daysPanel, BorderLayout.CENTER);
            calendar.revalidate();
            calendar.repaint();
            dialog.pack();
        };
        renderCalendar[0].run();

        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dialog.dispose());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.add(cancelButton);
        dialog.add(calendar, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return result[0];
    }
}
