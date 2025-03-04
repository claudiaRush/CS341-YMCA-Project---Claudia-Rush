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

    // Constructor
    public Class(int classId, String className, String classDate, String location, String time, int memberFee, int nonMemberFee) {
        this.classId = classId;
        this.className = className;
        this.classDate = classDate;
        this.location = location;
        this.time = time;
        this.memberFee = memberFee;
        this.nonMemberFee = nonMemberFee;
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
}
