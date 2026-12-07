package main.java.university.model;

import com.google.gson.annotations.SerializedName;
import main.java.university.model.Globals.Role;
import main.java.university.model.Globals.ActiveStatus;

public class Student extends User {

    private String type, gender;

    @SerializedName("course_code")
    private String courseCode;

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
    @Override
    public String toString() {
        return super.toString()
                + " | Type: " + type
                + " | Gender: " + gender;
    }
}