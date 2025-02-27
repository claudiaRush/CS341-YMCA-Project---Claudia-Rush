package src;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Database {
    // TODO: add database connection data
    // url
    // user
    // password
    private Connection connection;


    public Database() {
        // Load the MySQL JDBC driver
        Class.forName("com.mysql.cj.jdbc.Driver");
        // TODO: update connection data 
        connection = DriverManager.getConnection(url, user, password);


    }


    // TODO: Insert data mathods

    // TODO: 


}