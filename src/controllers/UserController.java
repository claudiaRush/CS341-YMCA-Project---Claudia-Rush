package src.controllers;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Date;

import src.Database;
import src.models.User;

public class UserController {
    Database db;

    public UserController() {
        db = Database.getInstance();
    }

     // method to get staff information
     public User getUser(String username, String password) {
        User toReturn = null;
    
        try {
            ResultSet results = db.userLookup(username);
    
            if (results.next()) {  // Ensure there is a result
                int userId = results.getInt("UserId");
                String dbusername = results.getString("Username");
                String dbPassword = results.getString("Password");
                String email = results.getString("Email");
                String firstName = results.getString("FirstName");
                String lastName = results.getString("LastName");
                Date birthDate = results.getDate("BirthDate");
                boolean membership = results.getBoolean("Membership");
    
                // Check if password matches
                if (dbPassword.equals(password)) {
                    toReturn = new User(userId, dbusername, email, password, firstName, lastName, membership, birthDate);
                }
            }
    
            results.close(); // Close ResultSet to avoid memory leaks
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return toReturn;
    }
    

    // not needed not but finish later
    public void updateUser(User user){
        return;
    }
}

