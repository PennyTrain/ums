package main.java.university;

import main.java.university.data.ImportJson;
import main.java.university.model.Course;
import main.java.university.model.Department;
import main.java.university.model.Module;
import main.java.university.model.User;
import main.java.university.ui.MainFrame;

import java.io.IOException;
import java.util.ArrayList;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) throws IOException {
        // Load the JSON and receive the list returned by loadUsers().
        ArrayList<User> users = ImportJson.loadUsers();
        ArrayList<Course> courses = ImportJson.loadCourses();
        ArrayList<Module> modules = ImportJson.loadModules();
        ArrayList<Department> departments = ImportJson.loadDepartments();
        // Create and display the interface on Swing's UI thread.
        SwingUtilities.invokeLater(() -> {
            // Pass the imported list into the window.
            MainFrame frame = new MainFrame(users, courses, modules, departments);
            frame.setVisible(true);
        });
    }
}