package main.java.university.model;

import com.google.gson.annotations.SerializedName;
import main.java.university.model.Globals.Role;
import main.java.university.model.Globals.ActiveStatus;

import java.util.ArrayList;

public class Student extends User {

    private String type, gender;

    @SerializedName("course_code")
    private String courseCode;
    @SerializedName("module_codes")
    private ArrayList<String> moduleCodes = new ArrayList<>();

    public Student(int id, String firstName, String lastName,
                   String email, String department, String password,
                   String type, String gender, String courseCode, ActiveStatus active) {

        super(id, firstName, lastName, email, department, password,
                Role.STUDENT, active);

        this.type = type;
        this.gender = gender;
        this.courseCode = courseCode;
    }

    public String getType() {
        return type;
    }

    public String getGender() {
        return gender;
    }

    public String getCourseCode() { return courseCode; }
    /**
     * Checks whether this student is enrolled on the specified module.
     *
     * @param moduleCode the module code to check
     * @return true if the module code is present in the student's assignments
     */
    public boolean isEnrolledOnModule(String moduleCode) {
        return moduleCode != null && moduleCodes != null && moduleCodes.contains(moduleCode);
    }

    @Override
    public String toString() {
        return super.toString()
                + " | Type: " + type
                + " | Gender: " + gender;
    }
}