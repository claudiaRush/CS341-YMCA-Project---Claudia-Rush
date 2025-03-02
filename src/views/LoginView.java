package src.views;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class LoginView {
    private JPanel panel;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    
    public LoginView(){
        panel = new JPanel();

        JLabel usernameLabel = new JLabel("Username: ");
        usernameField = new JTextField(10);
        JLabel passwordLabel = new JLabel("Password: ");
        passwordField = new JPasswordField(10);
        loginButton = new JButton("Login");

        panel.add(usernameLabel);
        panel.add(usernameField);
        panel.add(passwordLabel);
        panel.add(passwordField);
        panel.add(loginButton);
        
    }

    public JPanel getPanel(){
       return panel;
    }
}
