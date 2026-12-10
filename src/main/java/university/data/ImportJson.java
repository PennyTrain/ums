package main.java.university.data;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import main.java.university.model.*;
import main.java.university.model.Globals.Role;
import main.java.university.model.Module;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

/**
 * Imports university users, courses, modules and departments from JSON files.
 *
 * <p>Each file must contain a JSON array. Relative file paths are resolved
 * against the application's current working directory.</p>
 */
public class ImportJson {

    /**
     * Shared Gson instance used to convert JSON records into Java objects.
     */
    private static final Gson GSON = new Gson();

    /**
     * Reads a JSON file and returns its top-level array.
     *
     * @param filePath the file path, relative to the working directory
     *                 or an absolute path
     * @return the JSON array read from the file
     * @throws IOException if the file does not exist or cannot be read
     * @throws com.google.gson.JsonSyntaxException if the JSON cannot be parsed
     * @throws IllegalStateException if the top-level JSON value is not an array
     */
    private static JsonArray readJsonArray(String filePath)
            throws IOException {

        String json = Files.readString(Path.of(filePath));
        return JsonParser.parseString(json).getAsJsonArray();
    }

    /**
     * Loads users from {@code src/resources/data/users.json}.
     *
     * <p>Each record must contain a {@code role} matching a {@link Role}
     * constant exactly: {@code STUDENT}, {@code STAFF} or {@code ADMIN}.
     * The role determines whether a {@link Student}, {@link Staff} or
     * {@link Admin} object is created.</p>
     *
     * @return a modifiable list of users in file order, or an empty list
     *         if the JSON array is empty
     * @throws IOException if the users file cannot be read
     * @throws com.google.gson.JsonSyntaxException if the JSON cannot be parsed
     *         or a record cannot be converted to its user subclass
     * @throws IllegalStateException if the top-level value is not an array
     *         or a user entry is not a JSON object
     * @throws IllegalArgumentException if a role does not match a
     *         {@link Role} constant exactly
     * @throws NullPointerException if a user entry has no {@code role} property
     * @throws UnsupportedOperationException if a role is JSON null or an object
     */
    public static ArrayList<User> loadUsers() throws IOException {

        JsonArray jsonUsers = readJsonArray("src/resources/data/users.json");
        ArrayList<User> users = new ArrayList<>();

        for (JsonElement element : jsonUsers) {

            Role role = Role.valueOf(
                    element.getAsJsonObject()
                            .get("role")
                            .getAsString()
            );

            // Select the concrete subclass for this user's role.
            User user = switch (role) {
                case STUDENT -> GSON.fromJson(element, Student.class);
                case STAFF -> GSON.fromJson(element, Staff.class);
                case ADMIN -> GSON.fromJson(element, Admin.class);
            };

            users.add(user);
        }

        return users;
    }

    /**
     * Loads courses from {@code src/resources/data/courses.json}.
     *
     * @return a modifiable list of courses in file order, or an empty list
     *         if the JSON array is empty
     * @throws IOException if the courses file cannot be read
     * @throws com.google.gson.JsonSyntaxException if the JSON cannot be parsed
     *         or a record cannot be converted to a {@link Course}
     * @throws IllegalStateException if the top-level JSON value is not an array
     */
    public static ArrayList<Course> loadCourses() throws IOException {

        JsonArray jsonCourses = readJsonArray("src/resources/data/courses.json");
        ArrayList<Course> courses = new ArrayList<>();

        for (JsonElement element : jsonCourses) {
            courses.add(GSON.fromJson(element, Course.class));
        }

        return courses;
    }

    /**
     * Loads modules from {@code src/resources/data/modules.json}.
     *
     * @return a modifiable list of modules in file order, or an empty list
     *         if the JSON array is empty
     * @throws IOException if the modules file cannot be read
     * @throws com.google.gson.JsonSyntaxException if the JSON cannot be parsed
     *         or a record cannot be converted to a {@link Module}
     * @throws IllegalStateException if the top-level JSON value is not an array
     */
    public static ArrayList<main.java.university.model.Module> loadModules()
            throws IOException {

        JsonArray jsonModules = readJsonArray("src/resources/data/modules.json");
        ArrayList<main.java.university.model.Module> modules = new ArrayList<>();

        for (JsonElement element : jsonModules) {
            modules.add(GSON.fromJson(element, Module.class));
        }

        return modules;
    }

    /**
     * Loads departments from {@code src/resources/data/departments.json}.
     *
     * @return a modifiable list of departments in file order, or an empty list
     *         if the JSON array is empty
     * @throws IOException if the departments file cannot be read
     * @throws com.google.gson.JsonSyntaxException if the JSON cannot be parsed
     *         or a record cannot be converted to a {@link Department}
     * @throws IllegalStateException if the top-level JSON value is not an array
     */
    public static ArrayList<main.java.university.model.Department> loadDepartments()
            throws IOException {

        JsonArray jsonDepartments = readJsonArray(
                "src/resources/data/departments.json"
        );

        ArrayList<Department> departments = new ArrayList<>();

        for (JsonElement element : jsonDepartments) {
            departments.add(
                    GSON.fromJson(element, Department.class)
            );
        }

        return departments;
    }
}