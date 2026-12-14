package main.java.university.ui;

import main.java.university.model.User;
import main.java.university.model.Globals.Role;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class UsersPanel extends JPanel {

    private final ArrayList<User> users;
    private final JPanel userListPanel;

    public UsersPanel(ArrayList<User> users, boolean canCreateUsers, Runnable onCreateUser) {

        this.users = users;
        this.setLayout(new BorderLayout(10, 15));
        this.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("Users", SwingConstants.CENTER);
        heading.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));

        // Buttons for choosing which users to display.
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton studentsButton = new JButton("Students");
        JButton staffButton = new JButton("Staff");
        JButton adminButton = new JButton("Administrators");

        studentsButton.addActionListener(e -> showUsers(Role.STUDENT));
        staffButton.addActionListener(e -> showUsers(Role.STAFF));
        adminButton.addActionListener(e -> showUsers(Role.ADMIN));
        buttonPanel.add(studentsButton);
        buttonPanel.add(staffButton);
        buttonPanel.add(adminButton);

        // Only display this button when the caller allows it.
        if (canCreateUsers) {
            JButton createUserButton = new JButton("Create user");

            createUserButton.addActionListener(e -> onCreateUser.run());

            buttonPanel.add(createUserButton);
        }

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.add(heading, BorderLayout.NORTH);
        headerPanel.add(buttonPanel, BorderLayout.CENTER);

        // Only this panel changes when a role button is clicked.
        userListPanel = new JPanel(
                new GridLayout(0, 1, 10, 10)
        );

        userListPanel.add(
                new JLabel("Choose a user list above.")
        );

        this.add(headerPanel, BorderLayout.NORTH);
        this.add(userListPanel, BorderLayout.CENTER);
    }

    private void showUsers(Role roleToShow) {
        userListPanel.removeAll();
        int numberShown = 0;
        for (User user : users) {
            if (user.getRole() == roleToShow) {
                JPanel userPanel = new JPanel(new GridLayout(0, 1));
                userPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                userPanel.add(new JLabel("Name: " + user.getFullName()));
                userPanel.add(new JLabel("ID: " + user.getId()));
                userPanel.add(new JLabel("Email: " + user.getEmail()));
                userPanel.add(new JLabel("Role: " + user.getRole()));
                userListPanel.add(userPanel);
                numberShown++;
            }
        }

        if (numberShown == 0) {
            userListPanel.add(new JLabel("No users found for role: " + roleToShow));
        }

        userListPanel.revalidate();
        userListPanel.repaint();
    }
}