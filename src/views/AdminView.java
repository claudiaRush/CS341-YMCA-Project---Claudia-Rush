package src.views;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import javax.swing.*;
import src.models.Staff;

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
    }

    public JPanel getPanel() {
        return panel;
    }
}
