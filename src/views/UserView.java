package src.views;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Map;

//  COMPLETED
public class CalendarView {
    private JPanel panel;
    private JTable calendarTable;
    private JLabel monthLabel;
    private YearMonth currentMonth;
    private Map<Integer, String> classSchedule; // Maps day to available classes
    private Map<Integer, String> enrolledClasses; // Maps enrolled classes
    private Map<Integer, Integer> memberFees; // Maps day to member fees
    private Map<Integer, Integer> nonMemberFees; // Maps day to non-member fees
    
    public CalendarView(Map<Integer, String> classSchedule, Map<Integer, String> enrolledClasses, Map<Integer, Integer> memberFees, Map<Integer, Integer> nonMemberFees) {
        this.classSchedule = classSchedule;
        this.enrolledClasses = enrolledClasses;
        this.memberFees = memberFees;
        this.nonMemberFees = nonMemberFees;
        this.currentMonth = YearMonth.now();
        panel = new JPanel(new BorderLayout());
        
        JPanel headerPanel = new JPanel();
        JButton prevButton = new JButton("<");
        JButton nextButton = new JButton(">");
        monthLabel = new JLabel("", SwingConstants.CENTER);
        
        prevButton.addActionListener(e -> changeMonth(-1));
        nextButton.addActionListener(e -> changeMonth(1));
        
        headerPanel.add(prevButton);
        headerPanel.add(monthLabel);
        headerPanel.add(nextButton);
        
        panel.add(headerPanel, BorderLayout.NORTH);
        
        calendarTable = new JTable(6, 7); // 6 rows, 7 columns for the month
        calendarTable.setRowHeight(50);
        updateCalendar();
        
        panel.add(new JScrollPane(calendarTable), BorderLayout.CENTER);
        
        // Sidebar for enrolled classes
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createTitledBorder("Enrolled Classes"));
        
        for (String enrolledClass : enrolledClasses.values()) {
            sidebar.add(new JLabel(enrolledClass));
        }
        
        panel.add(sidebar, BorderLayout.EAST);
    }
    
    private void updateCalendar() {
        String[] columnNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 6);
        
        LocalDate firstDay = currentMonth.atDay(1);
        int startDay = firstDay.getDayOfWeek().getValue() % 7; // Adjust for Sunday start
        int daysInMonth = currentMonth.lengthOfMonth();
        
        int row = 0;
        for (int i = 1; i <= daysInMonth; i++) {
            int column = (startDay + i - 1) % 7;
            String displayText = "" + i;
            if (classSchedule.containsKey(i)) {
                displayText += " - " + classSchedule.get(i);
                if (memberFees.containsKey(i) && nonMemberFees.containsKey(i)) {
                    displayText += " ($" + memberFees.get(i) + " member / $" + nonMemberFees.get(i) + " non-member)";
                }
            }
            model.setValueAt(displayText, row, column);
            if (column == 6) row++;
        }
        
        calendarTable.setModel(model);
        monthLabel.setText(currentMonth.getMonth() + " " + currentMonth.getYear());
        
        // Highlight days with classes
        calendarTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value != null && classSchedule.containsKey(Integer.parseInt(value.toString().split(" ")[0]))) {
                    c.setBackground(Color.GREEN);
                } else {
                    c.setBackground(Color.WHITE);
                }
                return c;
            }
        });
    }
    
    private void changeMonth(int offset) {
        currentMonth = currentMonth.plusMonths(offset);
        updateCalendar();
    }
    
    public JPanel getPanel() {
        return panel;
    }
}

