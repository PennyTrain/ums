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
import java.util.ArrayList;
import java.io.IOException;
import java.io.UncheckedIOException;

/** Owns application navigation, the signed-in user and account-creation checks. */
public class MainFrame extends JFrame {

    private final JPanel navPanel, contentPanel;
    private final JLabel accountLabel;
    private final ArrayList<User> users;
    private final ArrayList<Course> courses;
    private final ArrayList<Module> modules;
    private final ArrayList<Department> departments;
    private final AuthenticationService authenticationService;
    private User currentUser;

    public MainFrame(ArrayList<User> users, ArrayList<Course> courses,
                     ArrayList<Module> modules, ArrayList<Department> departments) {
        UiTheme.install();
        this.users = users;
        this.courses = courses;
        this.modules = modules;
        this.departments = departments;
        authenticationService = new AuthenticationService(users);
        setTitle("University Course Management");
        setSize(1060, 760);
        setMinimumSize(new Dimension(900, 620));
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JButton homeButton = UiTheme.navButton("Home");
        JButton logoutButton = UiTheme.navButton("Log out");
        homeButton.addActionListener(e -> showHome());
        logoutButton.addActionListener(e -> confirmLogout());
        accountLabel = UiTheme.label("", Font.PLAIN, 12, UiTheme.MUTED);
        navPanel = createNavigationBar(homeButton, logoutButton, accountLabel);
        add(navPanel, BorderLayout.NORTH);

        // List panels own their table scroll panes; the frame does not nest another one.
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(UiTheme.BACKGROUND);
        add(contentPanel, BorderLayout.CENTER);
        JLabel footer = UiTheme.label("University Course Management", Font.PLAIN, 11, UiTheme.MUTED);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 26, 12, 26));
        add(footer, BorderLayout.SOUTH);
        getContentPane().setBackground(UiTheme.BACKGROUND);
        showLogin();
        setLocationRelativeTo(null);
    }

    static JPanel createNavigationBar(JButton home, JButton logout, JLabel account) {
        JPanel bar = new JPanel(new BorderLayout(16, 0));
        bar.setBackground(UiTheme.NAVY);
        bar.setBorder(BorderFactory.createEmptyBorder(16, 26, 16, 26));
        JPanel brand = new JPanel(new GridLayout(2, 1, 0, 2));
        brand.setOpaque(false);
        brand.add(UiTheme.label("University", Font.BOLD, 12, UiTheme.ACCENT));
        brand.add(UiTheme.label("Course management", Font.BOLD, 17, UiTheme.INK));
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        left.setOpaque(false);
        left.add(brand);
        left.add(home);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);
        account.setForeground(UiTheme.MUTED);
        account.setFont(UiTheme.SMALL);
        account.setPreferredSize(new Dimension(240, 24));
        right.add(account);
        right.add(logout);
        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    static JPanel createHomeView(User user, int userCount, int courseCount, int moduleCount,
                                 Runnable onUsers, Runnable onCourses, Runnable onModules) {
        JPanel page = UiTheme.page();
        page.add(UiTheme.header("Overview",
                "Welcome back, " + user.getFullName() + ". Select an area to continue."), BorderLayout.NORTH);
        JPanel shortcuts = new JPanel(new GridLayout(1, 3, 18, 0));
        shortcuts.setOpaque(false);
        JButton people = UiTheme.menuButton("Users", "Students, staff and administrators", userCount + " accounts");
        JButton courses = UiTheme.menuButton("Courses", "Qualifications and their students", courseCount + " courses");
        JButton modules = UiTheme.menuButton("Modules", "Module records and teaching groups", moduleCount + " records");
        people.addActionListener(e -> onUsers.run());
        courses.addActionListener(e -> onCourses.run());
        modules.addActionListener(e -> onModules.run());
        shortcuts.add(people);
        shortcuts.add(courses);
        shortcuts.add(modules);

        JPanel account = UiTheme.card(new BorderLayout(0, 12));
        account.add(UiTheme.label("Your account", Font.BOLD, 12, UiTheme.ACCENT), BorderLayout.NORTH);
        JPanel details = new JPanel(new GridLayout(0, 1, 0, 8));
        details.setOpaque(false);
        details.add(UiTheme.label(user.getFullName(), Font.BOLD, 18, UiTheme.INK));
        details.add(UiTheme.label(user.getEmail(), Font.PLAIN, 14, UiTheme.MUTED));
        String department = user.getDepartment() == null ? "Department not assigned" : user.getDepartment();
        details.add(UiTheme.label(roleLabel(user.getRole()) + "  ·  " + department, Font.PLAIN, 12, UiTheme.MUTED));
        account.add(details, BorderLayout.CENTER);
        JPanel body = new JPanel(new BorderLayout(0, 22));
        body.setOpaque(false);
        body.add(shortcuts, BorderLayout.NORTH);
        body.add(account, BorderLayout.CENTER);
        JPanel workspace = new JPanel(new BorderLayout());
        workspace.setOpaque(false);
        workspace.add(body, BorderLayout.NORTH);
        page.add(workspace, BorderLayout.CENTER);
        return page;
    }

    private static String roleLabel(Role role) {
        return switch (role) {
            case STUDENT -> "Student";
            case STAFF -> "Staff";
            case ADMIN -> "Administrator";
        };
    }

    private void showPage(JPanel page) {
        contentPanel.removeAll();
        contentPanel.add(page, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showLogin() {
        navPanel.setVisible(false);
        showPage(new LoginPanel(authenticationService, user -> {
            currentUser = user;
            String account = user.getFullName() + "  ·  " + roleLabel(user.getRole());
            accountLabel.setText(account);
            accountLabel.setToolTipText(account);
            navPanel.setVisible(true);
            showHome();
        }));
    }

    private void confirmLogout() {
        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to log out?",
                "Confirm logout", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) logout();
    }

    private void logout() {
        currentUser = null;
        accountLabel.setText("");
        showLogin();
    }

    private void showHome() {
        if (currentUser == null || !currentUser.isActive()) {
            logout();
            return;
        }
        showPage(createHomeView(currentUser, users.size(), courses.size(), modules.size(),
                this::showUsersPanel, this::showCoursesPanel, this::showModulesPanel));
    }

    private int getNextUserId() {
        int highestId = 0;
        for (User user : users) highestId = Math.max(highestId, user.getId());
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
        CreateUserPanel form = new CreateUserPanel(getNextUserId(), courses, departments, newUser -> {
            createUser(newUser);
            showUsersPanel();
        });
        JPanel page = UiTheme.page();
        JButton back = UiTheme.secondaryButton("Back to users");
        back.addActionListener(e -> showUsersPanel());
        JPanel header = UiTheme.header("Create user", "Set up an account and assign its university details.");
        header.add(UiTheme.action(back), BorderLayout.EAST);
        page.add(header, BorderLayout.NORTH);
        page.add(UiTheme.scroll(form), BorderLayout.CENTER);
        showPage(page);
    }

    private void showUsersPanel() {
        if (currentUser == null || !currentUser.isActive()) {
            logout();
            return;
        }
        showPage(new UsersPanel(users, canCreateUsers(), this::showCreateUserPanel));
    }

    private void showModulesPanel() {
        if (currentUser == null || !currentUser.isActive()) {
            logout();
            return;
        }
        showPage(new ModulesPanel(users, modules));
    }

    private void showCoursesPanel() {
        if (currentUser == null || !currentUser.isActive()) {
            logout();
            return;
        }
        showPage(new CoursesPanel(users, courses, modules));
    }

    private void createUser(User newUser) {
        if (!canCreateUsers()) throw new SecurityException("Only administrators can create users.");
        for (User existingUser : users) {
            if (existingUser.getId() == newUser.getId()) {
                throw new IllegalArgumentException("That ID is already used. Reopen the creation form.");
            }
            if (newUser.getEmail().equalsIgnoreCase(existingUser.getEmail())) {
                throw new IllegalArgumentException("An account already uses that email address.");
            }
        }
        String courseCode = null;
        if (newUser instanceof Student) courseCode = ((Student) newUser).getCourseCode();
        else if (newUser instanceof Staff) courseCode = ((Staff) newUser).getCourseCode();
        if (courseCode != null) {
            boolean courseExists = false;
            for (Course course : courses) {
                if (course.getCode().equals(courseCode)) {
                    courseExists = true;
                    break;
                }
            }
            if (!courseExists) throw new IllegalArgumentException("That course code does not exist.");
        }
        try {
            ImportJson.appendUser(newUser);
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Unable to save the user to users.json. Check the file location and write permissions.", e);
        }
        users.add(newUser);
    }
}
