package main.java.university.model;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;

/**
 * Represents a university course, including its code, name, department
 * and associated module codes.
 */
public class Course {

    /**
     * The course code used to identify the course.
     */
    private String code;

    /**
     * The course name displayed to users.
     */
    private String name;

    /**
     * The name of the department responsible for the course.
     */
    private String department;

    /**
     * Codes identifying the modules associated with this course.
     *
     * <p>Mapped to the JSON property {@code module_codes} by Gson.
     * This field is not initialised by the constructor.</p>
     */
    @SerializedName("module_codes")
    private ArrayList<String> moduleCodes;

    /**
     * Creates a course with the supplied code, name and department.
     *
     * <p>The module codes remain {@code null} until populated, for example
     * when Gson imports a {@code module_codes} array from JSON.</p>
     *
     * @param code the course code
     * @param name the course name
     * @param department the name of the responsible department
     */
    public Course(String code, String name, String department) {
        this.code = code;
        this.name = name;
        this.department = department;
    }

    /**
     * Returns the module codes associated with this course.
     *
     * <p>The returned list is the course's actual list, rather than a copy.
     * Changing its contents also changes the course's module codes.</p>
     *
     * @return the module codes, or {@code null} if not populated
     */
    public ArrayList<String> getModuleCodes() {
        return moduleCodes;
    }

    /**
     * Returns the course code.
     *
     * @return the course code
     */
    public String getCode() {
        return code;
    }

    /**
     * Returns the course name.
     *
     * @return the course name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the name of the department responsible for the course.
     *
     * @return the department name
     */
    public String getDepartment() {
        return department;
    }
}