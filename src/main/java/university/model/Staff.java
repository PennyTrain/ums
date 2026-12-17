package main.java.university.model;

import com.google.gson.annotations.SerializedName;
import main.java.university.model.Globals.Role;
import main.java.university.model.Globals.ActiveStatus;

import java.util.ArrayList;

public class Staff extends User {
    // stay in naming conventions
    @SerializedName("weekly_hours")
    private int weeklyHours;
    @SerializedName("max_modules")
    private int maxModules;
    @SerializedName("course_code")
    private String courseCode;
    @SerializedName("module_codes")
    private ArrayList<String> moduleCodes = new ArrayList<>();


    public Staff(int id, String firstName, String lastName,
                 String email, String department, String password,
                 int weeklyHours, int maxModules, String courseCode, ActiveStatus active) {

        super(id, firstName, lastName, email, department, password,
                Role.STAFF, active);

        this.weeklyHours = weeklyHours;
        this.maxModules = maxModules;
        this.courseCode = courseCode;
    }

    public int getWeeklyHours() { return weeklyHours; }
    public int getMaxModules() { return maxModules; }
    public String getCourseCode() { return courseCode; }

    public boolean isAssignedToModule(String moduleCode) {
        return moduleCode != null && moduleCodes != null && moduleCodes.contains(moduleCode);
    }

//    @Override
//    public String toString() {
//        return super.toString()
//                + " | Weekly hours: " + weeklyHours
//                + " | Maximum modules: " + maxModules;
//    }
}