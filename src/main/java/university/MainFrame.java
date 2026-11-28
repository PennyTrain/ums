package main.java.university;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;

import main.java.university.Globals.Role;

public class MainFrame extends JFrame {
        JPanel navPanel, contentPanel, footerPanel, userPanel, coursesPanel;
        JButton homeButton, coursesButton, studentsButton, staffButton, modulesButton;
        JLabel label;
        JTextField input;
        // Because student extends user, I add field user
        private ArrayList<User> users;
        private ArrayList<Course> courses;
        private ArrayList<Module> modules;

    public MainFrame(ArrayList<User> users,
                     ArrayList<Course> courses,
                     ArrayList<Module> modules) {
        this.users = users;
        this.courses = courses;
        this.modules = modules;

        this.setSize(600, 600);
        this.setLayout(new BorderLayout());

        // Navbar
        navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        navPanel.setBackground(Color.BLACK);
        navPanel.setSize(600, 100);

        // Navbar buttons
        homeButton = new JButton("Home");
        coursesButton = new JButton("Courses");
        studentsButton = new JButton("Students");
        staffButton = new JButton("Staff");
        modulesButton = new JButton("Modules");

        // Telling the button what to do
        studentsButton.addActionListener(
                e -> showUsers(Role.STUDENT)
        );

        staffButton.addActionListener(
                e -> showUsers(Role.STAFF)
        );

        coursesButton.addActionListener(
                e -> showCourses()
        );

        modulesButton.addActionListener(
                e -> showModules()
        );

        // ADD Navbar
        this.add(navPanel, BorderLayout.NORTH);
        navPanel.add(homeButton);
        navPanel.add(studentsButton);
        navPanel.add(coursesButton);
        navPanel.add(staffButton);
        navPanel.add(modulesButton);


        // Content
        contentPanel = new JPanel();
        contentPanel.setBackground(Color.GRAY);

        // ADD Content SCROLLABLE
        this.add(new JScrollPane(contentPanel), BorderLayout.CENTER);


        // Footer
        footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 50, 20));
        footerPanel.setBackground(Color.BLACK);

        // ADD Footer
        this.add(footerPanel, BorderLayout.SOUTH);
        this.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

// Show students when the window first opens.
        showUsers(Role.STUDENT);
    }

    private void showUsers(Role roleToShow) {
        // Remove the previous screen's components.
        contentPanel.removeAll();
        // Display one user panel per row.
        contentPanel.setLayout(new GridLayout(0, 1, 10, 10));
        int numberShown = 0;
        // Look through every imported user.
        for (User user : users) {
            // Display only users matching the requested role.
            if (user.getRole() == roleToShow) {
                // Keep this person's details together.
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
        // Recalculate the layout and redraw the content.
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    private void showCourses() {
        // Remove whatever was previously displayed.
        contentPanel.removeAll();
        // Display one course panel per row.
        contentPanel.setLayout(new GridLayout(0, 1, 10, 10));
        // Look through every imported course.
        for (Course course : courses) {
            // Keep this course's details together.
            JPanel coursePanel = new JPanel(new GridLayout(0, 1));
            coursePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            coursePanel.add(new JLabel("Course: " + course.getName()));
            coursePanel.add(new JLabel("Code: " + course.getCode()));
            coursePanel.add(new JLabel("Department: " + course.getDepartment()));
            contentPanel.add(coursePanel);
        }
        // Explain when the list contains no courses.
        if (courses.isEmpty()) {
            contentPanel.add(
                    new JLabel("No courses found.")
            );
        }
        // Update the layout and redraw the panel.
        contentPanel.revalidate();
        contentPanel.repaint();
    }
//    https://www.geeksforgeeks.org/java/hashset-in-java/
    private void showModules() {
        contentPanel.removeAll();
        contentPanel.setLayout(new GridLayout(0, 1, 10, 10));
        // Start a fresh set of displayed names whenever this screen opens.
        HashSet<String> displayedNames = new HashSet<>();
        // Copy the list so sorting doesn't change the original list.
        ArrayList<Module> sortedModules = new ArrayList<>(modules);

        // Sort alphabetically by name, ignoring capitalisation.
        sortedModules.sort(
                Comparator.comparing(
                        Module::getName,
                        String.CASE_INSENSITIVE_ORDER
                )
        );
        for (Module module : modules) {
            String name = module.getName();
            if (displayedNames.contains(name)) {
                continue;
            }
            displayedNames.add(name);

            JPanel modulePanel = new JPanel(new GridLayout(0,1));
            modulePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            modulePanel.add(new JLabel("Module Name: " + module.getName()));
            modulePanel.add(new JLabel("Code: " + module.getCode()));
            modulePanel.add(new JLabel("Academic Year: " + module.getAcademicYear()));
            contentPanel.add(modulePanel);
            if (modules.isEmpty()) {
                contentPanel.add(
                        new JLabel("No modules found.")
                );
            }
            // Update the layout and redraw the panel.
            contentPanel.revalidate();
            contentPanel.repaint();
        }
    }
}
