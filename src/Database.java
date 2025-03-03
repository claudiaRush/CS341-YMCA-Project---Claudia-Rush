
package src;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import src.models.Class;
import src.models.User;
import src.models.Staff;

public class Database {
    // TODO: add database connection data
    private static Database instance;
    private String url = "jdbc:mysql://127.0.0.1:3306/database";
    private String user = "root";
    private String password = "hoyT256045!";
    private Connection connection;

    public Database() {
        try{ // Load the MySQL JDBC driver
            //Class.forName("com.mysql.cj.jdbc.Driver");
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

    
    // TODO:

}