package main.java.university.model;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;

public class Course {
    private String code, name, department;

    @SerializedName("module_codes")
    private ArrayList<String> moduleCodes;

    public Course(String code, String name, String department) {
        this.code = code;
        this.name = name;
        this.department = department;
    }

    public ArrayList<String> getModuleCodes() { return moduleCodes; }
    public String getCode() {
        return code;
    }
    public String getName() {
        return name;
    }
    public String getDepartment() {
        return department;
    }
}
