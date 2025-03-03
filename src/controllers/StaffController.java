package src.controllers;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Date;

import src.Database;
import src.models.Staff;

public class StaffController {
    Database db;

    public StaffController() {
        db = Database.getInstance();
    }

    // method to get staff information
    public Staff getStaff(String username, String password) {
        Staff toReturn = null;
    
        try {
            ResultSet results = db.staffLookup(username);
    
            if (results.next()) {  // Ensure there is a result
                int staffId = results.getInt("StaffId");
                String staffUsername = results.getString("StaffUsername");
                String staffPassword = results.getString("StaffPassword");
                String staffEmail = results.getString("StaffEmail");
                String firstName = results.getString("FirstName");
                String lastName = results.getString("LastName");
                Date birthdate = results.getDate("BirthDate");
                String role = results.getString("Role");
    
                // Check if password matches
                if (staffPassword.equals(password)) {
                    toReturn = new Staff(staffId, staffUsername, staffEmail, password, birthdate, firstName, lastName, role);
                }
            }
    
            results.close(); // Close ResultSet to avoid memory leaks
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return toReturn;
    }
    


    public List<Staff> getAllStaff() {
        List<Staff> staffMembers = new ArrayList<>();

        try {
            ResultSet results = db.getAllStaff();
            while(results.next()){
                int staffId = results.getInt("StaffId");
                String staffUsername = results.getString("StaffUsername");
                String staffPassword = results.getString("StaffPassword");
                String firstName = results.getString("FirstName");
                String lastName = results.getString("LastName");
                Date birthDate = results.getDate("BirthDate");
                String role = results.getString("Role");
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return staffMembers;
    }

    // not needed not but finish later
    public void updateStaff(Staff staff){
        return;
    }
}
