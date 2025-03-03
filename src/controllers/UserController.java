package src.controllers;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Date;

import src.Database;
import src.models.Class;

public class UserController {
    Database db;

    public UserController() {
        db = Database.getInstance();
    }

     // method to get staff information
     public User getUser(String username, String password){
        User toReturn = null;

        try {
            ResultSet results = db.userLookup(username);
            results.next();
            while(results.next()){
                int userId = results.getInt("UserId");
                String username = results.getString("Username");
                String password = results.getString("Password");
                String firstName = results.getString("FirstName");
                String lastName = results.getString("LastName");
                Date birthDate = results.getDate("BirthDate");
                String membership = results.getString("Membership");

            // check if password is correct
            if(Password.equals(password)){
                toReturn = new Staff(staffUsername, firstName, lastName, role, birthdate)
            }
        } catch (SQLException e){
            e.printStackTrace();
        }
        return toReturn;
    }

    // not needed not but finish later
    public void updateUser(User user){
        return;
    }
}

