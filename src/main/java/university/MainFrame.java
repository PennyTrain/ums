package main.java.university;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;

import main.java.university.Globals.Role;

public class MainFrame extends JFrame {

    private JPanel navPanel, contentPanel, footerPanel;

    private JButton homeButton, coursesButton, studentsButton;
    private JButton staffButton, modulesButton, adminButton;

    private ArrayList<User> users;
    private ArrayList<Course> courses;
    private ArrayList<Module> modules;

    public MainFrame(ArrayList<User> users,
                     ArrayList<Course> courses,
                     ArrayList<Module> modules) {

        this.users = users;
        this.courses = courses;
        this.modules = modules;

        this.setTitle("University Course Management");
        this.setSize(600, 600);
        this.setLayout(new BorderLayout());
        this.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        // Only the Home button belongs in the navbar.
        navPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 15, 10)
        );
        navPanel.setBackground(Color.BLACK);

        homeButton = new JButton("Home");
        coursesButton = new JButton("Courses");
        studentsButton = new JButton("Students");
        staffButton = new JButton("Staff");
        modulesButton = new JButton("Modules");
        adminButton = new JButton("Administrators");

        // Register listeners once; reuse these buttons on the home page.
        homeButton.addActionListener(e -> showHome());

        studentsButton.addActionListener(
                e -> showUsers(Role.STUDENT)
        );

        staffButton.addActionListener(
                e -> showUsers(Role.STAFF)
        );

        coursesButton.addActionListener(e -> showCourses());
        modulesButton.addActionListener(e -> showModules());

        adminButton.addActionListener(
                e -> showUsers(Role.ADMIN)
        );

        navPanel.add(homeButton);
        this.add(navPanel, BorderLayout.NORTH);

        // All pages share this scrollable content area.
        contentPanel = new JPanel();
        contentPanel.setBackground(Color.GRAY);

        this.add(
                new JScrollPane(contentPanel),
                BorderLayout.CENTER
        );

        footerPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 50, 20)
        );
        footerPanel.setBackground(Color.BLACK);

        this.add(footerPanel, BorderLayout.SOUTH);

        showHome();

        this.setLocationRelativeTo(null);
    }

    private void showHome() {

        contentPanel.removeAll();
        contentPanel.setLayout(new BorderLayout(0, 15));

        JLabel heading = new JLabel(
                "University Course Management",
                SwingConstants.CENTER
        );

        heading.setFont(
                new Font(Font.SANS_SERIF, Font.BOLD, 20)
        );

        heading.setBorder(
                BorderFactory.createEmptyBorder(20, 10, 0, 10)
        );

        JPanel menuPanel = new JPanel(
                new GridLayout(0, 2, 15, 15)
        );

        menuPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        menuPanel.add(studentsButton);
        menuPanel.add(staffButton);
        menuPanel.add(coursesButton);
        menuPanel.add(modulesButton);
        menuPanel.add(adminButton);

        contentPanel.add(heading, BorderLayout.NORTH);
        contentPanel.add(menuPanel, BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showUsers(Role roleToShow) {

        contentPanel.removeAll();
        contentPanel.setLayout(new GridLayout(0, 1, 10, 10));

        int numberShown = 0;

        for (User user : users) {

            if (user.getRole() == roleToShow) {

                JPanel userPanel = new JPanel(
                        new GridLayout(0, 1)
                );

                userPanel.setBorder(
                        BorderFactory.createEmptyBorder(10, 10, 10, 10)
                );

                userPanel.add(
                        new JLabel("Name: " + user.getFullName())
                );

                userPanel.add(
                        new JLabel("ID: " + user.getId())
                );

                userPanel.add(
                        new JLabel("Email: " + user.getEmail())
                );

                userPanel.add(
                        new JLabel("Role: " + user.getRole())
                );

                contentPanel.add(userPanel);
                numberShown++;
            }
        }

        if (numberShown == 0) {
            contentPanel.add(
                    new JLabel("No users found for role: " + roleToShow)
            );
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showCourses() {

        contentPanel.removeAll();
        contentPanel.setLayout(new GridLayout(0, 1, 10, 10));

        for (Course course : courses) {

            JPanel coursePanel = new JPanel(
                    new GridLayout(0, 1)
            );

            coursePanel.setBorder(
                    BorderFactory.createEmptyBorder(10, 10, 10, 10)
            );

            coursePanel.add(
                    new JLabel("Course: " + course.getName())
            );

            coursePanel.add(
                    new JLabel("Code: " + course.getCode())
            );

            coursePanel.add(
                    new JLabel("Department: " + course.getDepartment())
            );

            contentPanel.add(coursePanel);
        }

        if (courses.isEmpty()) {
            contentPanel.add(
                    new JLabel("No courses found.")
            );
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showModules() {

        contentPanel.removeAll();
        contentPanel.setLayout(new GridLayout(0, 1, 10, 10));

        HashSet<String> displayedNames = new HashSet<>();

        // Sort a copy so the imported list keeps its original order.
        ArrayList<Module> sortedModules = new ArrayList<>(modules);

        sortedModules.sort(
                Comparator.comparing(
                        Module::getName,
                        String.CASE_INSENSITIVE_ORDER
                )
        );

        for (Module module : sortedModules) {

            String name = module.getName();

            // Display the first record for each exact module name.
            if (displayedNames.contains(name)) {
                continue;
            }

            displayedNames.add(name);

            JPanel modulePanel = new JPanel(
                    new GridLayout(0, 1)
            );

            modulePanel.setBorder(
                    BorderFactory.createEmptyBorder(10, 10, 10, 10)
            );

            modulePanel.add(
                    new JLabel("Module Name: " + name)
            );

            modulePanel.add(
                    new JLabel("Code: " + module.getCode())
            );

            modulePanel.add(
                    new JLabel("Academic Year: " + module.getAcademicYear())
            );

            contentPanel.add(modulePanel);
        }

        if (modules.isEmpty()) {
            contentPanel.add(
                    new JLabel("No modules found.")
            );
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }
}