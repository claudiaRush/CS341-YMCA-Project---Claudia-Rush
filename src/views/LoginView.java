package src.views;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import src.controllers.StaffController;
import src.controllers.UserController;
import src.models.Staff;
import src.models.User;
import src.Database;

public class LoginView {
    private JPanel panel;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JComboBox<String> userTypeComboBox;

    public LoginView(JFrame frame) {
        panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Login");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        panel.add(new JLabel("User Type:"), gbc);

        userTypeComboBox = new JComboBox<>(new String[] { "Staff", "User" });
        gbc.gridx = 1;
        panel.add(userTypeComboBox, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(new JLabel("Username:"), gbc);

        usernameField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        panel.add(new JLabel("Password:"), gbc);

        passwordField = new JPasswordField(20);
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        loginButton = new JButton("Login");
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(loginButton, gbc);

        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = usernameField.getText();
                String password = new String(passwordField.getPassword());
                String userType = (String) userTypeComboBox.getSelectedItem();

                 
                Database db = Database.getInstance();
                int userId = db.validateUser(username, password); // This method should return the user's ID

                if (userId > 0) { // Successful login
                     db.setLoggedInUserId(userId); // Store the logged-in user's ID
                }
                if ("Staff".equals(userType)) {
                    StaffController sc = new StaffController();
                    Staff staff = sc.getStaff(username, password);

                    if (staff != null) {
                        if (staff.isAdmin()) {
                            frame.setContentPane(new AdminView(staff).getPanel());
                        } else if (staff.isInstructor()) {
                            frame.setContentPane(new InstructorView(staff).getPanel());
                        }
                        frame.revalidate();
                    } else {
                        JOptionPane.showMessageDialog(frame, "Invalid username or password", "Login Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                } else if ("User".equals(userType)) {
                    UserController uc = new UserController();
                    User user = uc.getUser(username, password);

                    if (user != null) {
                        // Set logged-in user ID in Database
                        Database.getInstance().setLoggedInUserId(user.getUserId());
     
                            // Open UserView
                        frame.setContentPane(new UserView().getPanel());
                        frame.revalidate();
                    } else {
                        JOptionPane.showMessageDialog(frame, "Invalid username or password", "Login Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });
    }

    public JPanel getPanel() {
        return panel;
    }
}
