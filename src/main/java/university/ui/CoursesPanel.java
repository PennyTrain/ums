package main.java.university.ui;

import main.java.university.model.Course;
import main.java.university.model.Student;
import main.java.university.model.User;
import main.java.university.model.Module;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;

public class CoursesPanel extends JPanel {
    private final ArrayList<Course> courses;
    private final JPanel courseListPanel;
    private ArrayList<User> users;
    private ArrayList<Module> modules;

    public CoursesPanel(ArrayList<User> users, ArrayList<Course> courses, ArrayList<Module> modules) {
        this.courses = courses;
        this.modules = modules;
        this.users = users;
        this.setLayout(new BorderLayout(10, 15));
        this.setBorder(BorderFactory.createEmptyBorder(20, 20, 20,20));
        JLabel heading = new JLabel("Courses", SwingConstants.CENTER);
        heading.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        courseListPanel = new JPanel(new GridLayout(0,1,10,10));
        this.add(heading, BorderLayout.NORTH);
        this.add(courseListPanel, BorderLayout.CENTER);
        showCourses();
    }

    private void showCourses() {
        courseListPanel.removeAll();
        HashSet<String> displayedNames = new HashSet<>();
        ArrayList<Course> sortedCourses = new ArrayList<>(courses);
        sortedCourses.sort(Comparator.comparing(Course::getName, String.CASE_INSENSITIVE_ORDER));
        for (Course course : sortedCourses) {
            String name = course.getName();
            if (displayedNames.contains(name)) { continue; }
            displayedNames.add(name);
            JPanel coursePanel = new JPanel(new GridLayout(0, 1));
            coursePanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
            coursePanel.add(new JLabel("Course Name: " + name));
            coursePanel.add(new JLabel("Course Code: " + course.getCode()));
            coursePanel.add(new JLabel("Deparment: " + course.getDepartment()));
            coursePanel.add(new JLabel("Module Codes: " + course.getModuleCodes()));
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
            courseListPanel.add(coursePanel);
        }
        if (courses.isEmpty()) {
            courseListPanel.add(new JLabel("No couses found"));
        }
        courseListPanel.revalidate();
        courseListPanel.repaint();
    }

    private void showCourseDetails(Course course) {
        courseListPanel.removeAll();
        courseListPanel.setLayout(new BorderLayout(0, 15));
        JLabel heading = new JLabel(course.getName(), SwingConstants.CENTER);
        JButton viewModulesButton = new JButton("View Modules");
        JButton viewStudentsButton = new JButton("View Students");
        viewModulesButton.addActionListener(e -> showModulesForCourse(course));
        viewStudentsButton.addActionListener(e -> showStudentsOnCourse(course));
        JPanel actionsPanel = new JPanel(new FlowLayout());
        actionsPanel.add(viewModulesButton);
        actionsPanel.add(viewStudentsButton);
        courseListPanel.add(heading, BorderLayout.NORTH);
        courseListPanel.add(actionsPanel, BorderLayout.CENTER);
        courseListPanel.revalidate();
        courseListPanel.repaint();
    }

    private void showModulesForCourse(Course course) {
        courseListPanel.removeAll();
        courseListPanel.setLayout(new GridLayout(0,1,10,10));
        ArrayList<String> courseModuleCodes = course.getModuleCodes();
        ArrayList<main.java.university.model.Module> sortedModules = new ArrayList<>(modules);
        sortedModules.sort(Comparator.comparing(main.java.university.model.Module::getName, String.CASE_INSENSITIVE_ORDER));
        int numberShown = 0;
        for (Module module : sortedModules) {
            if (courseModuleCodes != null && courseModuleCodes.contains(module.getCode())) {
                JPanel modulePanel = new JPanel(new GridLayout(0,1));
                modulePanel.add(new JLabel("Module Name: " + module.getName()));
                modulePanel.add(new JLabel("Code: " + module.getCode()));
                modulePanel.add(new JLabel("Academic Year: " + module.getAcademicYear()));
                courseListPanel.add(modulePanel);
                numberShown++;
            }
        }
        if (numberShown == 0) {
            courseListPanel.add(new JLabel("No modules found for " + course.getName()));
        }
        courseListPanel.revalidate();
        courseListPanel.repaint();
    }

    private void showStudentsOnCourse(Course course) {
        ArrayList<Student> studentsOnCourse = new ArrayList<>();
        for (User user : users) {
            if (user instanceof Student) {
                Student student = (Student) user;
                if (course.getCode().equals(student.getCourseCode())) {
                    studentsOnCourse.add(student);
                }
            }
        }
//        Supply a reference to the method, ready to be called on a student.
        studentsOnCourse.sort(Comparator.comparing(User::getFullName, String.CASE_INSENSITIVE_ORDER));
        courseListPanel.removeAll();
        courseListPanel.setLayout(new GridLayout(0,1,10,10));
        for (User student : studentsOnCourse) {
            JPanel studentPanel = new JPanel(new GridLayout(0,1));
            studentPanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
            studentPanel.add(new JLabel("Name: " + student.getFullName()));
            studentPanel.add(new JLabel("ID: " + student.getId()));
            studentPanel.add(new JLabel("Email: " + student.getEmail()));
            courseListPanel.add(studentPanel);
        }
        if (studentsOnCourse.isEmpty()) {
            courseListPanel.add(new JLabel("No students found for " + course.getName()));
        }
        courseListPanel.revalidate();
        courseListPanel.repaint();
    }
}
