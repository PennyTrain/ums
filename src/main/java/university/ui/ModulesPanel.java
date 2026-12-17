package main.java.university.ui;

import main.java.university.model.Staff;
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

/**
 * Displays modules alphabetically, showing the first record for each
 * exact module name.
 */
public class ModulesPanel extends JPanel {

    private final ArrayList<User> users;
    private final ArrayList<Module> modules;
    private final JPanel moduleListPanel;

    /**
     * Creates the module browser.
     *
     * @param users the users available for future module roster views
     * @param modules the imported module records
     */
    public ModulesPanel(ArrayList<User> users, ArrayList<Module> modules) {
        this.users = users;
        this.modules = modules;
        this.setLayout(new BorderLayout(10, 15));
        this.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel heading = new JLabel("Modules", SwingConstants.CENTER);
        heading.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        moduleListPanel = new JPanel(new GridLayout(0, 1, 10, 10));
        this.add(heading, BorderLayout.NORTH);
        this.add(moduleListPanel, BorderLayout.CENTER);
        showModules();
    }

    /**
     * Rebuilds the module list in alphabetical order.
     */
    private void showModules() {
        moduleListPanel.removeAll();
        HashSet<String> displayedNames = new HashSet<>();
        // Sort a copy so the original collection keeps its order.
        ArrayList<Module> sortedModules = new ArrayList<>(modules);
        sortedModules.sort(Comparator.comparing(Module::getName, String.CASE_INSENSITIVE_ORDER));
        for (Module module : sortedModules) {
            String name = module.getName();
            // Display the first record for each exact module name.
            if (displayedNames.contains(name)) { continue; }
            displayedNames.add(name);
            JPanel modulePanel = new JPanel(new GridLayout(0, 1));
            modulePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            modulePanel.add(new JLabel("Module Name: " + name));
            modulePanel.add(new JLabel("Code: " + module.getCode()));
            modulePanel.add(new JLabel("Academic Year: " + module.getAcademicYear()));
            MouseAdapter moduleClick = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    showModuleDetails(module);
                }
            };
            modulePanel.addMouseListener(moduleClick);
            for (Component component : modulePanel.getComponents()) {
                component.addMouseListener(moduleClick);
            }
            moduleListPanel.add(modulePanel);
        }
        if (modules.isEmpty()) {
            moduleListPanel.add(new JLabel("No modules found."));
        }

        moduleListPanel.revalidate();
        moduleListPanel.repaint();
    }

    private void showModuleDetails(Module module) {
        moduleListPanel.removeAll();
        moduleListPanel.setLayout(new BorderLayout(0, 15));
        JLabel heading = new JLabel(module.getName(), SwingConstants.CENTER);
        JButton viewStudentsButton = new JButton("View Students");
        JButton viewStaffButton = new JButton("View Staff");
        viewStudentsButton.addActionListener(e -> showStudentsOnModule(module));
        viewStaffButton.addActionListener(e -> showStaffOnModule(module));
        JPanel actionsPanel = new JPanel(new FlowLayout());
        actionsPanel.add(viewStaffButton);
        actionsPanel.add(viewStudentsButton);
        moduleListPanel.add(heading, BorderLayout.NORTH);
        moduleListPanel.add(actionsPanel, BorderLayout.CENTER);
        moduleListPanel.revalidate();
        moduleListPanel.repaint();
    }

    private void showStudentsOnModule(Module module) {
        ArrayList<Student> studentsOnModule = new ArrayList<>();
        for (User user : users) {
            if (user instanceof Student) {
                Student student = (Student) user;
                if (module.getCode().equals(student.getCourseCode())) {
                    student.isEnrolledOnModule(module.getCode());
                }
            }
        }
        studentsOnModule.sort(Comparator.comparing(User::getFullName, String.CASE_INSENSITIVE_ORDER));
        moduleListPanel.removeAll();
        moduleListPanel.setLayout(new GridLayout(0,1,10,10));
        for (User student : studentsOnModule) {
            JPanel studentPanel = new JPanel(new GridLayout(0,1));
            studentPanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
            studentPanel.add(new JLabel("Name: " + student.getFullName()));
            studentPanel.add(new JLabel("ID: " + student.getId()));
            studentPanel.add(new JLabel("Email: " + student.getEmail()));
            moduleListPanel.add(studentPanel);
        }
        if (studentsOnModule.isEmpty()) {
            moduleListPanel.add(new JLabel("No students found for " + module.getName()));
        }
        moduleListPanel.revalidate();
        moduleListPanel.repaint();

    }

    private void showStaffOnModule(Module module) {
        ArrayList<Staff> staffOnModule = new ArrayList<>();
        for (User user : users) {
            if (user instanceof Staff) {
                Staff staff = (Staff) user;
                if (module.getCode().equals(staff.getCourseCode())) {
                    staff.isAssignedToModule(module.getCode());
                }
            }
        }
        staffOnModule.sort(Comparator.comparing(User::getFullName, String.CASE_INSENSITIVE_ORDER));
        moduleListPanel.removeAll();
        moduleListPanel.setLayout(new GridLayout(0,1,10,10));
        for (User staff : staffOnModule) {
            JPanel staffPanel = new JPanel(new GridLayout(0,1));
            staffPanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
            staffPanel.add(new JLabel("Name: " + staff.getFullName()));
            staffPanel.add(new JLabel("ID: " + staff.getId()));
            staffPanel.add(new JLabel("Email: " + staff.getEmail()));
            moduleListPanel.add(staffPanel);
        }
        if (staffOnModule.isEmpty()) {
            moduleListPanel.add(new JLabel("No staff found for " + module.getName()));
        }
        moduleListPanel.revalidate();
        moduleListPanel.repaint();
    }
}