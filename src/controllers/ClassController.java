package src.controllers;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import src.Database;
import src.models.Program;

public class ClassController {
    Database db;

    public ClassController() {
        db = Database.getInstance();
    }

    public Program getClass(int classId){
        Program toReturn = null;
    
        try {
            ResultSet results = db.classLookup(classId);
    
            if (results.next()) {  // Ensure there is a result
                int dbClassId = results.getInt("ClassId");
                String className = results.getString("ClassName");
                String classDate = results.getString("ClassDate");
                String classLocation = results.getString("ClassLocation");
                String classTime = results.getString("ClassTime");
                int memberFee = results.getInt("MemberFee");
                int nonMemberFee = results.getInt("NonMemberFee");
            }
    
            results.close(); // Close ResultSet to avoid memory leaks
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return toReturn;
    }

    public List<Program> getAllClasses(){
        List<Program> classes = new ArrayList<>();

        try {
            ResultSet results = db.getAllClasses();
            while(results.next()){
                int classId = results.getInt("ClassId");
                String className = results.getString("ClassName");
                String classDate = results.getString("ClassDate");
                String classLocation = results.getString("ClassLocation");
                String classTime = results.getString("ClassTime");
                int memberFee = results.getInt("MemberFee");
                int nonMemberFee = results.getInt("NonMemberFee");
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return classes;
    }
}
