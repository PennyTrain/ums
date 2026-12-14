package main.java.university.ui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
//https://docs.oracle.com/javase/8/docs/api/java/awt/event/MouseAdapter.html
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import main.java.university.model.*;
import main.java.university.model.Module;
import main.java.university.model.Course;
import main.java.university.service.AuthenticationService;
import main.java.university.model.Globals.Role;

public class MainFrame extends JFrame {

    private JPanel navPanel, contentPanel, footerPanel, loginPanel;
    private JLabel userLabel, passwordLabel, message;
    private JButton homeButton, usersButton, coursesButton,
            modulesButton, logoutButton;
    private ArrayList<User> users;
    private ArrayList<Course> courses;
    private ArrayList<Module> modules;
    private ArrayList<Department> departments;
    private AuthenticationService authenticationService;
    private User currentUser;

    public MainFrame(ArrayList<User> users,
                     ArrayList<Course> courses,
                     ArrayList<Module> modules,
                     ArrayList<Department> departments) {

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
        navPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 15, 10)
        );

        navPanel.setBackground(Color.BLACK);

        // Navigation buttons.
        homeButton = new JButton("Home");
        usersButton = new JButton("Users");
        coursesButton = new JButton("Courses");
        modulesButton = new JButton("Modules");
        logoutButton = new JButton("Logout");

        homeButton.addActionListener(e -> showHome());
        usersButton.addActionListener(e -> showUsersPanel());
        coursesButton.addActionListener(e -> showCoursesPanel());
//        modulesButton.addActionListener(e -> showModules());
        modulesButton.addActionListener(e -> showModulesPanel());
        logoutButton.addActionListener(e -> logout());

        navPanel.add(homeButton);

        this.add(navPanel, BorderLayout.NORTH);

        // Shared scrollable content area.
        contentPanel = new JPanel();
        contentPanel.setBackground(Color.GRAY);

        this.add(
                new JScrollPane(contentPanel),
                BorderLayout.CENTER
        );

        showLogin();
        this.setLocationRelativeTo(null);
    }
    private void showLogin() {

        contentPanel.removeAll();
        contentPanel.setLayout(new BorderLayout());

        navPanel.setVisible(false);

        LoginPanel loginPanel = new LoginPanel(
                authenticationService,

                user -> {
                    currentUser = user;
                    navPanel.setVisible(true);
                    showHome();
                }
        );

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

    private void showCourses() {
        contentPanel.removeAll();
        contentPanel.setLayout(new GridLayout(0, 1, 10, 10));
        for (Course course : courses) {
            JPanel coursePanel = new JPanel(new GridLayout(0, 1));
            coursePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            coursePanel.add(new JLabel("Course: " + course.getName()));
            coursePanel.add(new JLabel("Code: " + course.getCode()));
            coursePanel.add(new JLabel("Department: " + course.getDepartment()));
            MouseAdapter courseClick = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    showCourseDetails(course);
                }
            };
            coursePanel.addMouseListener(courseClick);
            for (Component component : coursePanel.getComponents()) {
                component.addMouseListener(courseClick);
            }
            contentPanel.add(coursePanel);}
        if (courses.isEmpty()) {contentPanel.add(new JLabel("No courses found."));}
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    //    https://www.geeksforgeeks.org/java/hashset-in-java/
    private void showCourseDetails(Course course) {

        contentPanel.removeAll();
        contentPanel.setLayout(new BorderLayout(0, 15));

        JLabel heading = new JLabel(
                course.getName(),
                SwingConstants.CENTER
        );

        JButton viewModulesButton = new JButton("View modules");
        JButton viewStudentsButton = new JButton("View students");

        viewModulesButton.addActionListener(
                e -> showModulesForCourse(course)
        );

        viewStudentsButton.addActionListener(
                e -> showStudentsOnCourse(course)
        );

        JPanel actionsPanel = new JPanel(new FlowLayout());

        actionsPanel.add(viewModulesButton);
        actionsPanel.add(viewStudentsButton);

        contentPanel.add(heading, BorderLayout.NORTH);
        contentPanel.add(actionsPanel, BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showModulesForCourse(Course course) {
        contentPanel.removeAll();
        contentPanel.setLayout(new GridLayout(0,1,10,10));
        ArrayList<String> courseModuleCodes = course.getModuleCodes();
        ArrayList<main.java.university.model.Module> sortedModules =
                new ArrayList<>(modules);
        sortedModules.sort(
                Comparator.comparing(
                        main.java.university.model.Module::getName,
                        String.CASE_INSENSITIVE_ORDER
                )
        );
        int numberShown = 0;
        for (Module module : sortedModules) {
            if (courseModuleCodes != null && courseModuleCodes.contains(
                    module.getCode())) {
                JPanel modulePanel = new JPanel(new GridLayout(0,1));
                modulePanel.add(new JLabel("Module Name: " + module.getName()));
                modulePanel.add(new JLabel("Code: " + module.getCode()));
                modulePanel.add(new JLabel("Academic Year: " + module.getAcademicYear()));
                contentPanel.add(modulePanel);
                numberShown++;
            }
        }
        if (numberShown == 0) {
            contentPanel.add(new JLabel(
                    "no modules found for " + course.getName()
            ));
        }
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showStudentsOnCourse(Course course) {
        ArrayList<Student> studentsOnCourse = new ArrayList<>();
        for (User user : users) {
            // Check whether this object is a Student.
            if (user instanceof Student) {
                // Access the same object through a Student reference.
                Student student = (Student) user;
                if (course.getCode().equals(student.getCourseCode())) {
                    studentsOnCourse.add(student);
                }
            }
        }
        studentsOnCourse.sort(Comparator.comparing(
                User::getFullName, String.CASE_INSENSITIVE_ORDER
        ));
        contentPanel.removeAll();
        contentPanel.setLayout(new GridLayout(0, 1, 10, 10));
        for (User student : studentsOnCourse) {
            JPanel studentPanel = new JPanel(new GridLayout(0, 1));
            studentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            studentPanel.add(new JLabel("Name: " + student.getFullName()));
            studentPanel.add(new JLabel("ID: " + student.getId()));
            studentPanel.add(new JLabel("Email: " + student.getEmail()));
            contentPanel.add(studentPanel);
        }

        if (studentsOnCourse.isEmpty()) {contentPanel.add(
                new JLabel("No students found for " + course.getName()));
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private int getNextUserId() {
        int highestId = 0;
        for (User user : users) {highestId = Math.max(highestId, user.getId());}
        return highestId + 1;
    }

    private boolean canCreateUsers() {

        return currentUser != null
                && currentUser.isActive()
                && currentUser.getRole() == Role.ADMIN;
    }

    private void showCreateUserPanel() {

        if (!canCreateUsers()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Only administrators can create users."
            );

            return;
        }

        contentPanel.removeAll();
        contentPanel.setLayout(new BorderLayout());

        CreateUserPanel panel = new CreateUserPanel(
                getNextUserId(),
                courses,
                departments,
                newUser -> {
                    createUser(newUser);
                    showUsersPanel();
                }
        );

        contentPanel.add(panel, BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showUsersPanel() {
        // Only allow logged-in, active users into this screen.
        if (currentUser == null || !currentUser.isActive()) {
            logout();
            return;
        }
        contentPanel.removeAll();
        contentPanel.setLayout(new BorderLayout());
        UsersPanel usersPanel = new UsersPanel(
                users,
                canCreateUsers(),
                () -> showCreateUserPanel()
        );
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
        ModulesPanel modulesPanel = new ModulesPanel(
                users,
                modules
        );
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
        CoursesPanel coursesPanel = new CoursesPanel(
                users,
                courses,
                modules
        );
        contentPanel.add(coursesPanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void createUser(User newUser) {

        if (!canCreateUsers()) {
            throw new SecurityException(
                    "Only administrators can create users."
            );
        }

        for (User existingUser : users) {

            if (existingUser.getId() == newUser.getId()) {
                throw new IllegalArgumentException(
                        "That ID is already used. Reopen the creation form."
                );
            }

            if (newUser.getEmail().equalsIgnoreCase(
                    existingUser.getEmail())) {

                throw new IllegalArgumentException(
                        "An account already uses that email address."
                );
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
                throw new IllegalArgumentException(
                        "That course code does not exist."
                );
            }
        }

        users.add(newUser);
    }
}