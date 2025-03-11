package src.views;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

import java.awt.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import src.Database;

public class UserView {
    private JPanel panel;
    private JTable calendarTable, classTable;
    private JLabel monthLabel;
    private JButton prevButton, nextButton;
    private YearMonth currentMonth;
    private Map<Integer, String> classSchedule = new HashMap<>();
    private DefaultTableModel classTableModel;

    public UserView() {
        panel = new JPanel(new BorderLayout());
        currentMonth = YearMonth.now();

        // Top Panel for Month Navigation
        JPanel topPanel = new JPanel();
        prevButton = new JButton("<");
        nextButton = new JButton(">");
        monthLabel = new JLabel("", SwingConstants.CENTER);

        prevButton.addActionListener(e -> changeMonth(-1));
        nextButton.addActionListener(e -> changeMonth(1));

        topPanel.add(prevButton);
        topPanel.add(monthLabel);
        topPanel.add(nextButton);
        panel.add(topPanel, BorderLayout.NORTH);

        // Calendar Table
        calendarTable = new JTable();
        panel.add(new JScrollPane(calendarTable), BorderLayout.CENTER);

        // Class Details Table
        String[] classColumnNames = {"Date", "Class Name", "Time", "Member Price", "Non-Member Price", "Register"};
        classTableModel = new DefaultTableModel(classColumnNames, 0);
        classTable = new JTable(classTableModel);
        panel.add(new JScrollPane(classTable), BorderLayout.SOUTH);

        updateCalendar();
    }

    private void updateCalendar() {
        String[] columnNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 6);

        LocalDate firstDay = currentMonth.atDay(1);
        int startDay = firstDay.getDayOfWeek().getValue() % 7; // Adjust for Sunday start
        int daysInMonth = currentMonth.lengthOfMonth();

        loadClassSchedule();

        int row = 0;
        for (int i = 1; i <= daysInMonth; i++) {
            int column = (startDay + i - 1) % 7;
            String displayText = "" + i;

            if (classSchedule.containsKey(i)) {
                displayText += " - " + classSchedule.get(i);
            }
            model.setValueAt(displayText, row, column);
            if (column == 6) row++;
        }

        calendarTable.setModel(model);
        monthLabel.setText(currentMonth.getMonth() + " " + currentMonth.getYear());

        updateClassTable();
    }

    private void changeMonth(int offset) {
        currentMonth = currentMonth.plusMonths(offset);
        updateCalendar();
    }

    private void loadClassSchedule() {
        classSchedule.clear();
        Database db = Database.getInstance();
        Map<String, String[]> classData = db.getClassDetailsForMonth(currentMonth);
    
        for (Map.Entry<String, String[]> entry : classData.entrySet()) {
            LocalDate date = LocalDate.parse(entry.getKey()); // Parsing the date string
            if (date.getMonth() == currentMonth.getMonth() && date.getYear() == currentMonth.getYear()) {
                classSchedule.put(date.getDayOfMonth(), entry.getValue()[0]); // Class Name
            }
        }
    }
    

    private void updateClassTable() { 
        classTableModel.setRowCount(0); 
        Database db = Database.getInstance();
        Map<String, String[]> classData = db.getClassDetailsForMonth(currentMonth);
    
        // Get logged-in user ID from the Database
        int userId = db.getLoggedInUserId();
    
        for (Map.Entry<String, String[]> entry : classData.entrySet()) {
            String date = entry.getKey();
            String[] details = entry.getValue();
            
            // Create the button and set up action listener
            JButton registerButton = new JButton("Register");
            registerButton.addActionListener(e -> registerForClass(userId, date, details[0])); // Pass userId, date, and className
    
            // Add row to model (without button directly in the model)
            classTableModel.addRow(new Object[]{date, details[0], details[1], details[2], details[3], registerButton});
        }
    
        // Set the button renderer for the last column (the one containing buttons)
        classTable.getColumnModel().getColumn(5).setCellRenderer(new ButtonRenderer("Register"));
    }
    
    
    
    

    private void registerForClass(int userId, String date, String className) {
        Database db = Database.getInstance();
        boolean success = db.registerUserForClass(userId, date, className); // Pass user ID
    
        if (success) {
            JOptionPane.showMessageDialog(panel, "Registered successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(panel, "Registration failed.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    

    public JPanel getPanel() {
        return panel;
    }

// Inner class for rendering buttons in table
    public class ButtonRenderer extends JButton implements TableCellRenderer {

        public ButtonRenderer(String label) {
            super(label);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            // Set button text and behavior
            setText("Register"); // you can adjust this if needed
            return this;
        }
    }

}


