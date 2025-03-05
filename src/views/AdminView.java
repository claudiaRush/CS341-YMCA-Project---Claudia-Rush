package src.views;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import javax.swing.*;

import src.Database;
import src.models.Program;
import src.models.Staff;

public class AdminView {
    private JPanel panel;

    public AdminView(Staff staff) {
        panel = new JPanel(); // Initialize panel

        JButton addClassButton = new JButton("Add a New Class");
        panel.add(addClassButton);
        addClassButton.addActionListener(e -> addClassView()); // Calls the method to show the class form
    }

    private void addClassView() {
        JFrame frame = new JFrame("Add a New Class");
        JPanel addPanel = new JPanel();
        addPanel.setLayout(new BoxLayout(addPanel, BoxLayout.Y_AXIS));

        // Labels & Fields
        JTextField classField = new JTextField(20);
        JTextField dateField = new JTextField(20);
        JTextField locationField = new JTextField(20);
        JTextField timeField = new JTextField(20);
        JTextField memberField = new JTextField(20);
        JTextField nonMemberField = new JTextField(20);
        JTextField prerequisitesField = new JTextField(20);
        JTextField descriptionField = new JTextField(20);
        JTextField capacityField = new JTextField(20);

        JButton addToCalendar = new JButton("Add Class");

        addPanel.add(new JLabel("Class Name"));
        addPanel.add(classField);
        addPanel.add(new JLabel("Date"));
        addPanel.add(dateField);
        addPanel.add(new JLabel("Location"));
        addPanel.add(locationField);
        addPanel.add(new JLabel("Time"));
        addPanel.add(timeField);
        addPanel.add(new JLabel("Member Fee"));
        addPanel.add(memberField);
        addPanel.add(new JLabel("Non-Member Fee"));
        addPanel.add(nonMemberField);
        addPanel.add(new JLabel("Prerequisites"));
        addPanel.add(prerequisitesField);
        addPanel.add(new JLabel("Description"));
        addPanel.add(descriptionField);
        addPanel.add(new JLabel("Capacity"));
        addPanel.add(capacityField);
        addPanel.add(addToCalendar);

        frame.add(addPanel);
        frame.pack();
        frame.setVisible(true);

        // Button Logic
        addToCalendar.addActionListener(event -> {
            try {
                String name = classField.getText();
                String date = dateField.getText();
                String location = locationField.getText();
                String time = timeField.getText();
                double memberFee = Double.parseDouble(memberField.getText());
                double nonMemberFee = Double.parseDouble(nonMemberField.getText());
                String prerequisites = prerequisitesField.getText();
                String description = descriptionField.getText();
                int capacity = Integer.parseInt(capacityField.getText());

                Program newClass = new Program(name, date, location, time, memberFee, nonMemberFee, prerequisites, description, capacity);

                Database db = Database.getInstance();
                db.addToCalendar(newClass);

                JOptionPane.showMessageDialog(frame, "Class added successfully!");
                frame.dispose(); // Close window
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Error: Please enter valid numeric values for fees and capacity.");
            }
        });
    }

    public JPanel getPanel() {
        return panel;
    }
}



