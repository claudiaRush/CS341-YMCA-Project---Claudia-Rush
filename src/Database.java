
// package src;
// import java.sql.Connection;
// import java.sql.DriverManager;
// import java.sql.PreparedStatement;
// import java.sql.ResultSet;
// import java.sql.SQLException;
// import java.time.LocalDate;
// import java.time.YearMonth;
// import java.util.HashMap;
// import java.util.Map;

// import src.models.*;

// public class Database {
//     // TODO: add database connection data
//     private static Database instance;
//     private String url = "jdbc:sqlite:C:\\Users\\rayan\\Documents\\GitHub\\CS341\\src\\db.db";  
//     private Connection connection;
//     private int loggedInUserId; // Store the logged-in user's ID

//     public Database() {
//         try{ 
//             connection = DriverManager.getConnection(url);
//             System.out.println("Successfully Connected");
//         } catch (Exception e) {
//             System.out.println("SQLite JDBC Driver not found.");
//             e.printStackTrace();
//          } //catch (SQLException e) {
//     //         System.out.println("Cannot connect.");
//     //         e.printStackTrace();
//     //    }
//     }
//     public static Database getInstance() {
//         if (instance == null) {
//             instance = new Database();
//         }
//         return instance;
//     }

//     public Connection getConnection() {
//         return connection;
//     }

//     public void disconnect() {
//         try {
//             if (connection != null && !connection.isClosed()) {
//                 connection.close();
//                 System.out.println("Successfully Disconnected");
//             }
//         } catch (SQLException e) {
//             System.out.println("Cannot disconnect");
//             e.printStackTrace();
//         }
//     }
//     // TODO: Insert data mathods + sql queries

//     // 1. user sql statements:
//     // user lookup
//     public ResultSet userLookup(String username) {
//         ResultSet resultSet = null;
//         String sql = "SELECT UserId, Username, UserEmail, Password, FirstName, LastName, BirthDate, Membership FROM user WHERE Username = ?";
    
//         try {
//             PreparedStatement stmt = connection.prepareStatement(sql);
//             stmt.setString(1, username);
//             resultSet = stmt.executeQuery();
//         } catch (SQLException e) {
//             e.printStackTrace();
//         }
        
//         return resultSet;
//     }

//      // lookup user schedule
//      public ResultSet getUserSchedule(int userId) {
//         ResultSet resultSet = null;
//         String sql = "SELECT * " +
//                      "FROM class c " +
//                      "JOIN enrollment e ON c.ClassId = e.ClassId " +
//                      "WHERE e.UserId = ?";
    
//         try {
//             PreparedStatement stmt = connection.prepareStatement(sql);
//             stmt.setInt(1, userId);
//             resultSet = stmt.executeQuery();
//         } catch (SQLException e) {
//             e.printStackTrace();
//         }
    
//         return resultSet;
//     }
    
//     // 2. staff sql statements
//     // staff lookup
//     public ResultSet staffLookup(String username) {
//         ResultSet resultSet = null;
//         String sql = "SELECT StaffId, StaffUsername, StaffPassword, StaffEmail, FirstName, LastName, BirthDate, Role FROM staff WHERE StaffUsername = ?";
    
//         try {
//             PreparedStatement stmt = connection.prepareStatement(sql);
//             stmt.setString(1, username);
//             resultSet = stmt.executeQuery();
//         } catch (SQLException e) {
//             e.printStackTrace();
//         }
        
//         return resultSet;
//     }
    

//     // get all staff
//     public ResultSet getAllStaff() {
//         ResultSet resultSet = null;
//         String sql = "SELECT StaffId, StaffUsername, StaffPassword, FirstName, LastName, BirthDate, Role FROM staff";
    
//         try {
//             PreparedStatement stmt = connection.prepareStatement(sql);
//             resultSet = stmt.executeQuery();
//         } catch (SQLException e) {
//             e.printStackTrace();
//         }
        
//         return resultSet;
//     }
    
//     // 3. class sql statement
//     // lookup class
//     public ResultSet classLookup(int classId) {
//         ResultSet resultSet = null;
//         String sql = "SELECT *" +
//             " FROM class WHERE ClassId = ?";
    
//         try {
//             PreparedStatement stmt = connection.prepareStatement(sql);
//             stmt.setInt(1, classId);
//             resultSet = stmt.executeQuery();
//         } catch (SQLException e) {
//             e.printStackTrace();
//         }
        
//         return resultSet;
//     }

//     // get all classes
//     public ResultSet getAllClasses() {
//         ResultSet resultSet = null;
//         String sql = "SELECT * FROM class";
    
//         try {
//             PreparedStatement stmt = connection.prepareStatement(sql);
//             resultSet = stmt.executeQuery();
//         } catch (SQLException e) {
//             e.printStackTrace();
//         }
        
//         return resultSet;
//     }
    
//     // TODO:
//     public void addToCalendar(Program program){
//         String sql = "INSERT INTO `class` (ClassName, ClassDescription, Time, Date, Location, MemberFee, NonMemberFee, Prerequisite, Capacity) "
//                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";  // 9 placeholders now
    
//         try (PreparedStatement stmt = connection.prepareStatement(sql)) {
//             stmt.setString(1, program.getClassName());
//             stmt.setString(2, program.getDescription());
//             stmt.setString(3, program.getTime());
//             stmt.setString(4, program.getClassDate());
//             stmt.setString(5, program.getLocation());
//             stmt.setDouble(6, program.getMemberFee());
//             stmt.setDouble(7, program.getNonMemberFee());
//             stmt.setString(8, program.getPrerequisites());
//             stmt.setInt(9, program.getCapacity());
    
//             stmt.executeUpdate();
//             System.out.println("Class successfully added to the calendar!");
//         } catch (SQLException e) {
//             e.printStackTrace();
//         }
//     }

//     // method to delete a class: update name and description to let users know
//     public void deleteClass(Program program) {
//         String sql = "UPDATE class SET ClassName = 'CANCELLED: ' || ClassName, " +
//                      "Description = 'Apologies, this class has been cancelled. Check the calendar to register for another time/date!' " +
//                      "WHERE ClassId = ?";

        
//     }
    
//     public Map<String, String[]> getClassDetailsForMonth(YearMonth month) {
//     Map<String, String[]> classData = new HashMap<>();
//     String sql = "SELECT Date, ClassName, Time, MemberFee, NonMemberFee FROM class WHERE MONTH(Date) = ? AND YEAR(Date) = ?";

//     try (PreparedStatement stmt = connection.prepareStatement(sql)) {
//         // Set the parameters for the query
//         stmt.setInt(1, month.getMonthValue());  // Get the numeric month (1-12)
//         stmt.setInt(2, month.getYear());        // Get the year

//         ResultSet rs = stmt.executeQuery();
//         while (rs.next()) {
//             // Retrieve the date as a LocalDate
//             java.sql.Date sqlDate = rs.getDate("Date");
//             if (sqlDate != null) {
//                 LocalDate date = sqlDate.toLocalDate();  // Convert to LocalDate
//                 classData.put(date.toString(), new String[]{
//                     rs.getString("ClassName"),
//                     rs.getString("Time"),
//                     rs.getString("MemberFee"),
//                     rs.getString("NonMemberFee")
//                 });
//             }
//         }
//     } catch (SQLException e) {
//         e.printStackTrace();
//     }
//     return classData;
// }


// public boolean registerUserForClass(int userId, String date, String time, String className) {
//     String sql = "INSERT INTO enrollment (UserId, ClassId, RegistrationDate, RegistrationTime) " +
//                  "SELECT ?, c.ClassId, ? FROM class c WHERE c.ClassName = ?" +
//                  "AND NOT EXISTS (SELECT 1 FROM enrollment e " + // check for time conflicts
//                  "WHERE e.UserId = ? AND e.RegistrationDate = ? AND e.RegistrationTime";

//     try {
//         PreparedStatement stmt = connection.prepareStatement(sql);
//         stmt.setInt(1, userId);  // Use the passed userId
//         stmt.setString(2, date);
//         stmt.setString(3, time); 
//         stmt.setString(4, className);
//         stmt.setInt(5, userId);
//         stmt.setString(6, date);
//         stmt.setString(7, time); 

//         int rowsAffected = stmt.executeUpdate();
//         return rowsAffected > 0;
//     } catch (SQLException e) {
//         e.printStackTrace();
//         return false;
//     }
// }

// public void setLoggedInUserId(int userId) {
//     this.loggedInUserId = userId;
// }

// public int getLoggedInUserId() {
//     return loggedInUserId;
// }

// public int validateUser(String username, String password) {
//     String sql = "SELECT UserId FROM users WHERE Username = ? AND Password = ?";
//     try {
//         PreparedStatement stmt = connection.prepareStatement(sql);
//         stmt.setString(1, username);
//         stmt.setString(2, password);
//         ResultSet rs = stmt.executeQuery();
        
//         if (rs.next()) {
//             return rs.getInt("UserId"); // Return the user ID if login is successful
//         }
//     } catch (SQLException e) {
//         e.printStackTrace();
//     }
//     return -1; // Return -1 if login fails
// }

// }