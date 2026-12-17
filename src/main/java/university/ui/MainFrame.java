package main.java.university.ui;

import main.java.university.data.ImportJson;
import main.java.university.model.Course;
import main.java.university.model.Department;
import main.java.university.model.Module;
import main.java.university.model.Staff;
import main.java.university.model.Student;
import main.java.university.model.User;
import main.java.university.model.Globals.Role;
import main.java.university.service.AuthenticationService;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;

public class MainFrame extends JFrame {

    private JPanel navPanel, contentPanel;
    private JButton homeButton, usersButton, coursesButton, modulesButton, logoutButton;
    private ArrayList<User> users;
    private ArrayList<Course> courses;
    private ArrayList<Module> modules;
    private ArrayList<Department> departments;
    private AuthenticationService authenticationService;
    private User currentUser;

    public MainFrame(ArrayList<User> users, ArrayList<Course> courses,
                     ArrayList<Module> modules, ArrayList<Department> departments) {
        this.users = users;
        this.courses = courses;
        this.modules = modules;
        this.departments = departments;
        this.authenticationService = new AuthenticationService(users);

        this.setTitle("University Course Management");
        this.setSize(600, 600);
        this.setLayout(new BorderLayout());
        this.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        // Navbar.
        navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        navPanel.setBackground(Color.BLACK);

        homeButton = new JButton("Home");
        usersButton = new JButton("Users");
        coursesButton = new JButton("Courses");
        modulesButton = new JButton("Modules");
        logoutButton = new JButton("Logout");

        homeButton.addActionListener(e -> showHome());
        usersButton.addActionListener(e -> showUsersPanel());
        coursesButton.addActionListener(e -> showCoursesPanel());
        modulesButton.addActionListener(e -> showModulesPanel());
        logoutButton.addActionListener(e -> logout());

        navPanel.add(homeButton);
        this.add(navPanel, BorderLayout.NORTH);

        // Shared scrollable content area.
        contentPanel = new JPanel();
        contentPanel.setBackground(Color.GRAY);
        this.add(new JScrollPane(contentPanel), BorderLayout.CENTER);

        showLogin();
        this.setLocationRelativeTo(null);
    }

    private void showLogin() {
        contentPanel.removeAll();
        contentPanel.setLayout(new BorderLayout());
        navPanel.setVisible(false);

        LoginPanel loginPanel = new LoginPanel(authenticationService, user -> {
            currentUser = user;
            navPanel.setVisible(true);
            showHome();
        });

        contentPanel.add(loginPanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void logout() {
        currentUser = null;
        showLogin();
    }

    private void showHome() {
        contentPanel.removeAll();
        contentPanel.setLayout(new BorderLayout(0, 15));

        JLabel heading = new JLabel("University Course Management", SwingConstants.CENTER);
        heading.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        heading.setBorder(BorderFactory.createEmptyBorder(20, 10, 0, 10));

        JPanel menuPanel = new JPanel(new GridLayout(0, 2, 15, 15));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        menuPanel.add(usersButton);
        menuPanel.add(coursesButton);
        menuPanel.add(modulesButton);
        menuPanel.add(logoutButton);

        contentPanel.add(heading, BorderLayout.NORTH);
        contentPanel.add(menuPanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private int getNextUserId() {
        int highestId = 0;
        for (User user : users) {
            highestId = Math.max(highestId, user.getId());
        }
        return highestId + 1;
    }

    private boolean canCreateUsers() {
        return currentUser != null && currentUser.isActive() && currentUser.getRole() == Role.ADMIN;
    }

    private void showCreateUserPanel() {
        if (!canCreateUsers()) {
            JOptionPane.showMessageDialog(this, "Only administrators can create users.");
            return;
        }

        contentPanel.removeAll();
        contentPanel.setLayout(new BorderLayout());

        CreateUserPanel panel = new CreateUserPanel(getNextUserId(), courses, departments, newUser -> {
            createUser(newUser);
            showUsersPanel();
        });

        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showUsersPanel() {
        if (currentUser == null || !currentUser.isActive()) {
            logout();
            return;
        }

        contentPanel.removeAll();
        contentPanel.setLayout(new BorderLayout());

        UsersPanel usersPanel = new UsersPanel(users, canCreateUsers(), () -> showCreateUserPanel());
        contentPanel.add(usersPanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showModulesPanel() {
        if (currentUser == null || !currentUser.isActive()) {
            logout();
            return;
        }

        contentPanel.removeAll();
        contentPanel.setLayout(new BorderLayout());

        ModulesPanel modulesPanel = new ModulesPanel(users, modules);
        contentPanel.add(modulesPanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showCoursesPanel() {
        if (currentUser == null || !currentUser.isActive()) {
            logout();
            return;
        }

        contentPanel.removeAll();
        contentPanel.setLayout(new BorderLayout());

        CoursesPanel coursesPanel = new CoursesPanel(users, courses, modules);
        contentPanel.add(coursesPanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void createUser(User newUser) {
        if (!canCreateUsers()) {
            throw new SecurityException("Only administrators can create users.");
        }

        for (User existingUser : users) {
            if (existingUser.getId() == newUser.getId()) {
                throw new IllegalArgumentException("That ID is already used. Reopen the creation form.");
            }
            if (newUser.getEmail().equalsIgnoreCase(existingUser.getEmail())) {
                throw new IllegalArgumentException("An account already uses that email address.");
            }
        }

        String courseCode = null;
        if (newUser instanceof Student) {
            courseCode = ((Student) newUser).getCourseCode();
        } else if (newUser instanceof Staff) {
            courseCode = ((Staff) newUser).getCourseCode();
        }

        if (courseCode != null) {
            boolean courseExists = false;
            for (Course course : courses) {
                if (course.getCode().equals(courseCode)) {
                    courseExists = true;
                    break;
                }
            }
            if (!courseExists) {
                throw new IllegalArgumentException("That course code does not exist.");
            }
        }

        // Save to users.json before updating the shared list in memory.
        try {
            ImportJson.appendUser(newUser);
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Unable to save the user to users.json. Check the file location and write permissions.", e);
        }

        users.add(newUser);
    }
}
