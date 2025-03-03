package src.models;
import java.sql.Date;

// COMPLETED
public class Staff {
    private int staffId;
    private String staffUsername;
    private String staffEmail;
    private String password;
    private Date birthdate;
    private String firstName;
    private String lastName;
    private String role;

    // Constructor
    public Staff(int staffId, String staffUsername, String staffEmail, String password, Date birthdate, String firstName, String lastName, String role) {
        this.staffId = staffId;
        this.staffUsername = staffUsername;
        this.staffEmail = staffEmail;
        this.password = password;
        this.birthdate = birthdate;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
    }

    // Getters and Setters
    public int getStaffId() {
        return staffId;
    }

    public void setStaffId(int staffId) {
        this.staffId = staffId;
    }

    public String getStaffUsername() {
        return staffUsername;
    }

    public void setStaffUsername(String staffUsername) {
        this.staffUsername = staffUsername;
    }

    public String getStaffEmail() {
        return staffEmail;
    }

    public void setStaffEmail(String staffEmail) {
        this.staffEmail = staffEmail;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Date getBirthdate() {
        return birthdate;
    }

    public void setBirthdate(Date birthdate) {
        this.birthdate = birthdate;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isAdmin() {
        return "Admin".equalsIgnoreCase(role);
    }

    public boolean isInstructor() {
        return "Instructor".equalsIgnoreCase(role);
    }

    public boolean isDesk() {
        return "Desk".equalsIgnoreCase(role);
    }
}
