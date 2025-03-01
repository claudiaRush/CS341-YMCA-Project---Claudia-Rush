package src;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;

import javax.swing.JFrame;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import src.views.LoginView;


public class YMCA {
    
    public static void main(String[] args) {
        // Connect to the database
        Database db = Database.getInstance();

        JFrame frame = new JFrame("Sports Management System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH); // Make the frame take up the whole screen

        // Add a WindowListener to handle the window closing event
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                db.disconnect();
            }
        });

        // Set the initial view
        frame.setContentPane(new LoginView(frame).getPanel());
        frame.setVisible(true);
        
    }
}
