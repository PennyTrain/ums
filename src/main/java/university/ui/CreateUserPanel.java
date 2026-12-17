package main.java.university.ui;

import main.java.university.model.User;
import main.java.university.model.Student;
import main.java.university.model.Staff;
import main.java.university.model.Admin;
import main.java.university.model.Course;
import main.java.university.model.Department;
import main.java.university.model.Globals.Role;
import main.java.university.model.Globals.ActiveStatus;
import main.java.university.model.Globals.StudyMode;
import main.java.university.model.Globals.Gender;
import main.java.university.security.PasswordUtils;

import javax.swing.*;
import java.awt.*;
import java.io.UncheckedIOException;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.function.Consumer;

/** Collects account details and submits the completed user to the frame. */
public class CreateUserPanel extends JPanel implements Scrollable {

    private final JTextField firstNameField, lastNameField, emailField;
    private final JTextField weeklyHoursField, maxModulesField;
    private final JComboBox<String> departmentBox;
    private final JComboBox<Course> courseBox;
    private final JComboBox<StudyMode> studyModeBox;
    private final JComboBox<Gender> genderBox;
    private final JComboBox<Role> roleBox;
    private final JComboBox<ActiveStatus> activeBox;
    private final JPasswordField passwordField;
    private final JLabel messageLabel;
    private final int newUserId;
    private final Consumer<User> onCreateUser;

    public CreateUserPanel(int newUserId, ArrayList<Course> courses,
                           ArrayList<Department> departments, Consumer<User> onCreateUser) {
        this.newUserId = newUserId;
        this.onCreateUser = onCreateUser;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        firstNameField = new JTextField(20);
        lastNameField = new JTextField(20);
        emailField = new JTextField(20);
        weeklyHoursField = new JTextField(20);
        maxModulesField = new JTextField(20);
        passwordField = new JPasswordField(20);
        for (JTextField field : new JTextField[]{firstNameField, lastNameField, emailField,
                weeklyHoursField, maxModulesField, passwordField}) UiTheme.styleInput(field);

        departmentBox = new JComboBox<>();
        ArrayList<Department> sortedDepartments = new ArrayList<>(departments);
        sortedDepartments.sort(Comparator.comparing(Department::getName, String.CASE_INSENSITIVE_ORDER));
        for (Department department : sortedDepartments) departmentBox.addItem(department.getName());
        departmentBox.setSelectedIndex(-1);

        // Display course names, retaining Course objects and a nullable assignment.
        courseBox = new JComboBox<>();
        courseBox.addItem(null);
        ArrayList<Course> sortedCourses = new ArrayList<>(courses);
        sortedCourses.sort(Comparator.comparing(Course::getName, String.CASE_INSENSITIVE_ORDER));
        for (Course course : sortedCourses) courseBox.addItem(course);
        courseBox.setSelectedItem(null);
        courseBox.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value,
                                                                    int index, boolean selected, boolean focused) {
                super.getListCellRendererComponent(list, value, index, selected, focused);
                String name = value instanceof Course course ? course.getName() : "No course assigned";
                setText(name);
                setToolTipText(name);
                return this;
            }
        });

        studyModeBox = new JComboBox<>(StudyMode.values());
        studyModeBox.setSelectedItem(StudyMode.FULL_TIME);
        genderBox = new JComboBox<>(Gender.values());
        genderBox.setSelectedItem(Gender.UNSPECIFIED);
        roleBox = new JComboBox<>(Role.values());
        roleBox.setSelectedItem(Role.STUDENT);
        roleBox.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value,
                                                                    int index, boolean selected, boolean focused) {
                super.getListCellRendererComponent(list, value, index, selected, focused);
                if (value instanceof Role role) setText(switch (role) {
                    case STUDENT -> "Student";
                    case STAFF -> "Staff";
                    case ADMIN -> "Administrator";
                });
                return this;
            }
        });
        activeBox = new JComboBox<>(ActiveStatus.values());
        activeBox.setSelectedItem(ActiveStatus.ACTIVE);
        activeBox.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value,
                                                                    int index, boolean selected, boolean focused) {
                super.getListCellRendererComponent(list, value, index, selected, focused);
                if (value instanceof ActiveStatus status) {
                    setText(status == ActiveStatus.ACTIVE ? "Active" : "Inactive");
                }
                return this;
            }
        });
        for (JComboBox<?> box : new JComboBox<?>[]{departmentBox, courseBox, studyModeBox,
                genderBox, roleBox, activeBox}) UiTheme.styleCombo(box);

        JPanel accountFields = fields();
        accountFields.add(field("First name *", firstNameField));
        accountFields.add(field("Last name *", lastNameField));
        accountFields.add(field("Email address *", emailField));
        accountFields.add(field("Password *", passwordField));
        accountFields.add(field("Department *", departmentBox));
        accountFields.add(field("Role *", roleBox));
        accountFields.add(field("Account status", activeBox));

        JPanel studyFields = fields();
        studyFields.add(field("Study mode", studyModeBox));
        studyFields.add(field("Gender", genderBox));
        JPanel academicFields = new JPanel(new BorderLayout(0, 16));
        academicFields.setOpaque(false);
        academicFields.add(field("Course (optional)", courseBox), BorderLayout.NORTH);
        academicFields.add(studyFields, BorderLayout.CENTER);

        JPanel teachingFields = fields();
        teachingFields.add(field("Weekly hours", weeklyHoursField));
        teachingFields.add(field("Maximum modules", maxModulesField));

        JPanel sections = new JPanel();
        sections.setOpaque(false);
        sections.setLayout(new BoxLayout(sections, BoxLayout.Y_AXIS));
        sections.add(section("Account details", accountFields));
        sections.add(Box.createVerticalStrut(16));
        sections.add(section("Course and study details", academicFields));
        sections.add(Box.createVerticalStrut(16));
        sections.add(section("Teaching allocation · staff only", teachingFields));
        sections.add(Box.createVerticalStrut(18));

        messageLabel = UiTheme.label(" ", Font.PLAIN, 13, UiTheme.ERROR);
        messageLabel.setName("createUserMessage");
        JButton submitButton = UiTheme.primaryButton("Create");
        submitButton.setToolTipText("Create this university account");
        JPanel actions = new JPanel(new BorderLayout(16, 0));
        actions.setOpaque(false);
        actions.add(UiTheme.label("* Required fields", Font.PLAIN, 12, UiTheme.MUTED), BorderLayout.WEST);
        actions.add(submitButton, BorderLayout.EAST);
        JPanel footer = new JPanel(new BorderLayout(0, 12));
        footer.setOpaque(false);
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        footer.add(messageLabel, BorderLayout.NORTH);
        footer.add(actions, BorderLayout.CENTER);
        sections.add(footer);
        add(sections, BorderLayout.NORTH);

        roleBox.addActionListener(e -> updateRoleFields());
        updateRoleFields();
        submitButton.addActionListener(e -> attemptCreateUser());
    }

    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() { return false; }
    @Override public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) { return 20; }
    @Override public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
        return Math.max(20, (orientation == SwingConstants.VERTICAL ? visible.height : visible.width) - 20);
    }

    private JPanel fields() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 18, 16));
        panel.setOpaque(false);
        return panel;
    }

    private JPanel field(String title, JComponent input) {
        JPanel panel = new JPanel(new BorderLayout(0, 7));
        panel.setOpaque(false);
        JLabel label = UiTheme.label(title, Font.PLAIN, 13, UiTheme.INK);
        label.setLabelFor(input);
        panel.add(label, BorderLayout.NORTH);
        panel.add(input, BorderLayout.CENTER);
        return panel;
    }

    private JPanel section(String title, JPanel fields) {
        JPanel panel = UiTheme.card(new BorderLayout(0, 16));
        panel.add(UiTheme.label(title, Font.BOLD, 16, UiTheme.INK), BorderLayout.NORTH);
        panel.add(fields, BorderLayout.CENTER);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return panel;
    }

    private void updateRoleFields() {
        Role role = (Role) roleBox.getSelectedItem();
        studyModeBox.setEnabled(role == Role.STUDENT);
        genderBox.setEnabled(role == Role.STUDENT);
        weeklyHoursField.setEnabled(role == Role.STAFF);
        maxModulesField.setEnabled(role == Role.STAFF);
        courseBox.setEnabled(role == Role.STUDENT || role == Role.STAFF);
    }

    private void showError(String message) {
        String safe = message == null ? "Unable to create the account." : message;
        safe = safe.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        messageLabel.setText("<html>" + safe + "</html>");
    }

    private void attemptCreateUser() {
        char[] password = passwordField.getPassword();
        messageLabel.setForeground(UiTheme.ERROR);
        try {
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String email = emailField.getText().trim();
            String department = (String) departmentBox.getSelectedItem();
            Role role = (Role) roleBox.getSelectedItem();
            ActiveStatus active = (ActiveStatus) activeBox.getSelectedItem();
            StudyMode studyMode = (StudyMode) studyModeBox.getSelectedItem();
            Gender gender = (Gender) genderBox.getSelectedItem();

            if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() || password.length == 0) {
                throw new IllegalArgumentException("Please complete first name, last name, email and password.");
            }
            if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                throw new IllegalArgumentException("Please enter a valid email address.");
            }
            if (department == null) throw new IllegalArgumentException("Please select a department.");
            if (role == null || active == null) {
                throw new IllegalArgumentException("Please select a role and active status.");
            }
            if (role == Role.STUDENT && (studyMode == null || gender == null)) {
                throw new IllegalArgumentException("Please select a study mode and gender option.");
            }

            Course selectedCourse = (Course) courseBox.getSelectedItem();
            String courseCode = selectedCourse != null && role != Role.ADMIN ? selectedCourse.getCode() : null;
            int weeklyHours = 0, maxModules = 0;
            if (role == Role.STAFF) {
                weeklyHours = Integer.parseInt(weeklyHoursField.getText().trim());
                maxModules = Integer.parseInt(maxModulesField.getText().trim());
                if (weeklyHours < 0 || maxModules < 0) {
                    throw new IllegalArgumentException("Weekly hours and max modules cannot be negative.");
                }
            }

            String passwordHash = PasswordUtils.hashPassword(password);
            User newUser = switch (role) {
                case STUDENT -> new Student(newUserId, firstName, lastName, email, department,
                        passwordHash, studyMode.name(), gender.name(), courseCode, active);
                case STAFF -> new Staff(newUserId, firstName, lastName, email, department,
                        passwordHash, weeklyHours, maxModules, courseCode, active);
                case ADMIN -> new Admin(newUserId, firstName, lastName, passwordHash, email, department, active);
            };
            // The frame checks permission and saves before updating the shared list.
            onCreateUser.accept(newUser);
        } catch (NumberFormatException e) {
            showError("Weekly hours and maximum modules must be whole numbers.");
        } catch (IllegalArgumentException | SecurityException e) {
            showError(e.getMessage());
        } catch (UncheckedIOException e) {
            showError(e.getMessage());
            e.printStackTrace();
        } catch (GeneralSecurityException e) {
            showError("Unable to hash the password; user not created.");
            e.printStackTrace();
        } finally {
            Arrays.fill(password, '\0');
            passwordField.setText("");
        }
    }
}
