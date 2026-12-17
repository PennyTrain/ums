package main.java.university.ui;

import main.java.university.model.User;
import main.java.university.model.Globals.Role;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;

/** Displays searchable user directories with an optional administrator action. */
public class UsersPanel extends JPanel {

    private final ArrayList<User> users;
    private final JPanel userListPanel;
    private final JButton studentsButton, staffButton, adminButton;

    public UsersPanel(ArrayList<User> users, boolean canCreateUsers, Runnable onCreateUser) {
        this.users = users;
        setLayout(new BorderLayout());
        JPanel page = UiTheme.page();
        JPanel header = UiTheme.header("Users", "Browse student, staff and administrator accounts.");
        if (canCreateUsers) {
            JButton create = UiTheme.primaryButton("+ Create user");
            create.addActionListener(e -> onCreateUser.run());
            header.add(UiTheme.action(create), BorderLayout.EAST);
        }

        JPanel directory = new JPanel(new BorderLayout(0, 16));
        directory.setOpaque(false);
        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tabs.setOpaque(false);
        studentsButton = UiTheme.secondaryButton("Students");
        staffButton = UiTheme.secondaryButton("Staff");
        adminButton = UiTheme.secondaryButton("Administrators");
        studentsButton.addActionListener(e -> showUsers(Role.STUDENT));
        staffButton.addActionListener(e -> showUsers(Role.STAFF));
        adminButton.addActionListener(e -> showUsers(Role.ADMIN));
        tabs.add(studentsButton);
        tabs.add(staffButton);
        tabs.add(adminButton);

        userListPanel = new JPanel(new BorderLayout());
        userListPanel.setOpaque(false);
        directory.add(tabs, BorderLayout.NORTH);
        directory.add(userListPanel, BorderLayout.CENTER);
        page.add(header, BorderLayout.NORTH);
        page.add(directory, BorderLayout.CENTER);
        add(page, BorderLayout.CENTER);
        showUsers(Role.STUDENT);
    }

    private void showUsers(Role role) {
        ArrayList<User> selected = new ArrayList<>();
        for (User user : users) {
            if (user.getRole() == role) selected.add(user);
        }
        selected.sort(Comparator.comparing(User::getFullName, String.CASE_INSENSITIVE_ORDER));
        Object[][] rows = new Object[selected.size()][4];
        for (int i = 0; i < selected.size(); i++) {
            User user = selected.get(i);
            rows[i] = new Object[]{user.getId(), user.getFullName(), user.getEmail(),
                    user.isActive() ? "Active" : "Inactive"};
        }
        String title = role == Role.STUDENT ? "Students" : role == Role.STAFF ? "Staff" : "Administrators";
        JTable table = UiTheme.table(new String[]{"ID", "Name", "Email", "Account"}, rows);
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(240);
        table.getColumnModel().getColumn(2).setPreferredWidth(320);
        JPanel results = new JPanel(new BorderLayout(0, 14));
        results.setOpaque(false);
        results.add(UiTheme.searchBar(table, "Search these accounts"), BorderLayout.NORTH);
        results.add(UiTheme.tableSection(title + " (" + selected.size() + ")", table), BorderLayout.CENTER);
        userListPanel.removeAll();
        userListPanel.add(results, BorderLayout.CENTER);
        select(studentsButton, role == Role.STUDENT);
        select(staffButton, role == Role.STAFF);
        select(adminButton, role == Role.ADMIN);
        userListPanel.revalidate();
        userListPanel.repaint();
    }

    private void select(JButton button, boolean selected) {
        button.setBackground(selected ? UiTheme.ACCENT : UiTheme.SURFACE);
        button.setForeground(selected ? UiTheme.ON_ACCENT : UiTheme.INK);
    }
}
