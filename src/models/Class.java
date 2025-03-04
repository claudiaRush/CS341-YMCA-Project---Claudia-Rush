package src.models;
import java.util.Date;

// COMPLETED
public class Class {
    private int classId;
    private String className;
    private String classDate;
    private String location;
    private String time;
    private int memberFee;
    private int nonMemberFee;
    private String prerequisites;
    private String description;
    private int capacity;

    // Constructor
<<<<<<< HEAD
    public Class(int classId, String className, Date classDate, String location, String time, int memberFee, int nonMemberFee, String prerequisites, String description, int capacity) {
=======
    public Class(int classId, String className, String classDate, String location, String time, int memberFee, int nonMemberFee) {
>>>>>>> 8f3af75f04934876e74378e1d4f39af05935f5a6
        this.classId = classId;
        this.className = className;
        this.classDate = classDate;
        this.location = location;
        this.time = time;
        this.memberFee = memberFee;
        this.nonMemberFee = nonMemberFee;
        this.prerequisites = prerequisites;
        this.description = description;
        this.capacity = capacity;
    }

    // Getters and Setters
    public int getClassId() {
        return classId;
    }

    public void setClassId(int classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getClassDate() {
        return classDate;
    }

    public void setClassDate(String classDate) {
        this.classDate = classDate;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public int getMemberFee() {
        return memberFee;
    }

    public void setMemberFee(int memberFee) {
        this.memberFee = memberFee;
    }

    public int getNonMemberFee() {
        return nonMemberFee;
    }

    public void setNonMemberFee(int nonMemberFee) {
        this.nonMemberFee = nonMemberFee;
    }

    public String getPrerequisites(){
        return prerequisites;
    }

    public void setPrerequisites(String prerequisites){
        this.prerequisites = prerequisites;
    }

    public String getDescription(){
        return description;
    }

    public void setDescription(String description){
        this.description = description;
    }

    public int getCapacity(){
        return capacity;
    }

    public void setCapacity(int capacity){
        this.capacity = capacity;
    }
}
