package main.java.university.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import main.java.university.model.*;
import main.java.university.model.Globals.Role;
import main.java.university.model.Module;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

/**
 * Imports university records and saves newly created users to JSON.
 *
 * <p>Each file must contain a JSON array. Relative file paths are resolved
 * against the application's current working directory.</p>
 */
public class ImportJson {

    /**
     * Shared Gson instance used to convert JSON records into Java objects.
     */
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting()
            .serializeNulls().disableHtmlEscaping().create();

    /** Shared by loading and saving so both operations use the same users file. */
    private static final Path USERS_FILE = Path.of("src/resources/data/users.json");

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

        JsonArray jsonUsers = readJsonArray(USERS_FILE.toString());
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
     * Appends a new account while preserving the existing JSON records and fields.
     *
     * <p>A temporary file is written before replacing the original. This method
     * does not change the application's in-memory user collection.</p>
     *
     * @param newUser the fully constructed account, containing a password hash
     * @throws IOException if the existing file cannot be read safely or saving fails
     * @throws IllegalArgumentException if the account is missing or its ID/email
     *         already exists in the file
     */
    public static synchronized void appendUser(User newUser) throws IOException {
        if (newUser == null || newUser.getEmail() == null || newUser.getEmail().isBlank()) {
            throw new IllegalArgumentException("A user with an email address is required.");
        }

        Path target = USERS_FILE.toAbsolutePath().normalize();
        JsonArray records;
        try {
            records = readJsonArray(target.toString());
        } catch (JsonParseException | IllegalStateException e) {
            throw new IOException("users.json must contain a readable JSON array.", e);
        }

        // Check the current file too, in case it changed after the application loaded.
        for (JsonElement element : records) {
            int existingId;
            String existingEmail;
            try {
                JsonObject record = element.getAsJsonObject();
                existingId = record.get("id").getAsInt();
                existingEmail = record.get("email").getAsString();
            } catch (IllegalArgumentException | IllegalStateException
                     | UnsupportedOperationException | NullPointerException e) {
                throw new IOException("users.json contains a record with an invalid ID or email.", e);
            }
            if (existingId == newUser.getId()) {
                throw new IllegalArgumentException(
                        "That ID already exists in users.json. Restart the application and try again.");
            }
            if (newUser.getEmail().equalsIgnoreCase(existingEmail)) {
                throw new IllegalArgumentException("An account already uses that email address.");
            }
        }

        // Serialize only the new object; old records may contain additional fields.
        try {
            records.add(GSON.toJsonTree(newUser, newUser.getClass()));
        } catch (JsonParseException e) {
            throw new IOException("The new account could not be converted to JSON.", e);
        }
        writeUserRecords(target, records);
    }

    /** Writes UTF-8 JSON through a temporary file beside the destination. */
    private static void writeUserRecords(Path target, JsonArray records) throws IOException {
        String json = GSON.toJson(records) + System.lineSeparator();
        Path temporary = Files.createTempFile(target.getParent(), "users-", ".tmp");
        try {
            Files.writeString(temporary, json, StandardCharsets.UTF_8);
            try {
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            try {
                Files.deleteIfExists(temporary);
            } catch (IOException | SecurityException ignored) {
                // Cleanup must not hide the original error or undo a successful save.
            }
        }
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
