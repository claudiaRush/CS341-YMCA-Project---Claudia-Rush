
package src;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import src.models.*;

public class Database {
    // TODO: add database connection data
    private static Database instance;
    private String url = "jdbc:mysql://127.0.0.1:3306/new_schema";
    private String user = "root";
    private String password = "hoyT256045!";
    private Connection connection;

    public Database() {
        try{ // Load the MySQL JDBC driver
            connection = DriverManager.getConnection(url, user, password);
            System.out.println("Successfully Connected");
        } catch (Exception e) {
            System.out.println("MySQL JDBC Driver not found.");
            e.printStackTrace();
         } //catch (SQLException e) {
    //         System.out.println("Cannot connect.");
    //         e.printStackTrace();
    //    }
    }
    public static Database getInstance() {
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    public void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Successfully Disconnected");
            }
        } catch (SQLException e) {
            System.out.println("Cannot disconnect");
            e.printStackTrace();
        }
    }
    // TODO: Insert data mathods + sql queries

    // 1. user sql statements:
    // user lookup
    public ResultSet userLookup(String username) {
        ResultSet resultSet = null;
        String sql = "SELECT UserId, Username, UserEmail, Password, FirstName, LastName, BirthDate, Membership FROM user WHERE Username = ?";
    
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, username);
            resultSet = stmt.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return resultSet;
    }

     // lookup user schedule
     public ResultSet getUserSchedule(int userId) {
        ResultSet resultSet = null;
        String sql = "SELECT * " +
                     "FROM class c " +
                     "JOIN enrollment e ON c.ClassId = e.ClassId " +
                     "WHERE e.UserId = ?";
    
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, userId);
            resultSet = stmt.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    
        return resultSet;
    }
    
    // 2. staff sql statements
    // staff lookup
    public ResultSet staffLookup(String username) {
        ResultSet resultSet = null;
        String sql = "SELECT StaffId, StaffUsername, StaffPassword, StaffEmail, FirstName, LastName, BirthDate, Role FROM staff WHERE StaffUsername = ?";
    
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, username);
            resultSet = stmt.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return resultSet;
    }
    

    // get all staff
    public ResultSet getAllStaff() {
        ResultSet resultSet = null;
        String sql = "SELECT StaffId, StaffUsername, StaffPassword, FirstName, LastName, BirthDate, Role FROM staff";
    
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            resultSet = stmt.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return resultSet;
    }
    
    // 3. class sql statement
    // lookup class
    public ResultSet classLookup(int classId) {
        ResultSet resultSet = null;
        String sql = "SELECT *" +
            " FROM class WHERE ClassId = ?";
    
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, classId);
            resultSet = stmt.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return resultSet;
    }

    // get all classes
    public ResultSet getAllClasses() {
        ResultSet resultSet = null;
        String sql = "SELECT * FROM class";
    
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            resultSet = stmt.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return resultSet;
    }
    
    // TODO:
    public void addToCalendar(Program program){
        String sql = "INSERT INTO `class` (ClassName, ClassDescription, Time, Date, Location, MemberFee, NonMemberFee, Prerequisite, Capacity) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";  // 9 placeholders now
    
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, program.getClassName());
            stmt.setString(2, program.getDescription());
            stmt.setString(3, program.getTime());
            stmt.setString(4, program.getClassDate());
            stmt.setString(5, program.getLocation());
            stmt.setDouble(6, program.getMemberFee());
            stmt.setDouble(7, program.getNonMemberFee());
            stmt.setString(8, program.getPrerequisites());
            stmt.setInt(9, program.getCapacity());
    
            stmt.executeUpdate();
            System.out.println("Class successfully added to the calendar!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    

}