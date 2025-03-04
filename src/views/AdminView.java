package src.views;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.lang.ModuleLayer.Controller;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;

import javax.swing.*;

import src.Database;
import src.controllers.ClassController;

import src.controllers.StaffController;
import src.controllers.UserController;
import src.models.Program;
import src.models.Staff;
import src.models.User;

public class AdminView {
    private JPanel panel;

    public AdminView(Staff staff){

        JButton addClassButton = new JButton("Add a New Class");
        panel.add(addClassButton);
        addClassButton.addActionListener(e -> addClassView());
    }

    private void addClassView(){
        //change some of these later to drop down of options to choose from
        JLabel classLabel = new JLabel("Class Name");
        JLabel dateLabel = new JLabel("Date");
        JLabel locationLabel = new JLabel("Location");
        JLabel timeLabel = new JLabel("Time");
        JLabel memberLabel = new JLabel("Member Fee");
        JLabel nonMemberLabel = new JLabel("Non Member Fee");
        JLabel prerequesitesLabel = new JLabel("Prerequisites");
        JLabel descriptionLabel = new JLabel("Class Description");
        JLabel capacityLabel = new JLabel("Max Capacity");

        JTextField classField = new JTextField(20);

        //enter date?
        DateFormat dateFormat = new SimpleDateFormat("dd MMM YYYY");
        JFormattedTextField dateField = new JFormattedTextField(dateFormat);

        JTextField locationField = new JTextField(20);
        JTextField timeField = new JTextField(20);
        JTextField memberField = new JTextField(20);
        JTextField nonMemberField = new JTextField(20);
        JTextField prerequesitesField = new JTextField(20);
        JTextField descriptionField = new JTextField(20);
        JTextField capacityField = new JTextField(20);
        
        JButton addToCalendar = new JButton("Add Class to Calendar");

        panel.add(classLabel);
        panel.add(classField);

        panel.add(dateLabel);
        panel.add(dateField);

        panel.add(locationLabel);
        panel.add(locationField);

        panel.add(timeLabel);
        panel.add(timeField);

        panel.add(memberLabel);
        panel.add(memberField);

        panel.add(nonMemberLabel);
        panel.add(nonMemberField);

        panel.add(prerequesitesLabel);
        panel.add(prerequesitesField);

        panel.add(descriptionLabel);
        panel.add(descriptionField);

        panel.add(capacityLabel);
        panel.add(capacityField);

        panel.add(addToCalendar);

        addToCalendar.addActionListener((new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String name = classField.getText();
                String date = dateField.getText();
                String location = locationField.getText();
                String time = timeField.getText();
                double memberFee = Double.parseDouble(memberField.getText());
                double nonMemberFee = Double.parseDouble(nonMemberField.getText());
                String prerequisites = prerequesitesField.getText();
                String description = descriptionField.getText();
                int capacity = Integer.parseInt(capacityField.getText());

                Program newClass = new Program(name, date, location, time,
                memberFee, nonMemberFee, prerequisites, description, capacity);

                Database db = Database.getInstance();
                db.addToCalendar(newClass);

    }

    public JPanel getPanel() {
        return panel;
    }
}
