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
import java.security.GeneralSecurityException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.function.Consumer;

public class CreateUserPanel extends JPanel {

    private JTextField firstNameField, lastNameField, emailField;
    private JTextField weeklyHoursField, maxModulesField;

    private JComboBox<String> departmentBox;
    private JComboBox<Course> courseBox;
    private JComboBox<StudyMode> studyModeBox;
    private JComboBox<Gender> genderBox;
    private JComboBox<Role> roleBox;
    private JComboBox<ActiveStatus> activeBox;

    private JPasswordField passwordField;
    private JLabel messageLabel;

    private final int newUserId;
    private final Consumer<User> onCreateUser;

    public CreateUserPanel(int newUserId,
                           ArrayList<Course> courses,
                           ArrayList<Department> departments,
                           Consumer<User> onCreateUser) {

        this.newUserId = newUserId;
        this.onCreateUser = onCreateUser;

        this.setLayout(new BorderLayout(10, 15));

        this.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel heading = new JLabel(
                "Create user",
                SwingConstants.CENTER
        );

        heading.setFont(
                new Font(Font.SANS_SERIF, Font.BOLD, 20)
        );

        // Ordinary text inputs.
        firstNameField = new JTextField(20);
        lastNameField = new JTextField(20);
        emailField = new JTextField(20);
        weeklyHoursField = new JTextField(20);
        maxModulesField = new JTextField(20);

        // Department dropdown, populated from the imported departments.
        departmentBox = new JComboBox<>();

        ArrayList<Department> sortedDepartments =
                new ArrayList<>(departments);

        sortedDepartments.sort(
                Comparator.comparing(
                        Department::getName,
                        String.CASE_INSENSITIVE_ORDER
                )
        );

        for (Department department : sortedDepartments) {
            departmentBox.addItem(department.getName());
        }

        // Require the person completing the form to choose a department.
        departmentBox.setSelectedIndex(-1);

        // Course dropdown.
        courseBox = new JComboBox<>();

        // Null means that a course has not been assigned.
        courseBox.addItem(null);

        ArrayList<Course> sortedCourses = new ArrayList<>(courses);

        sortedCourses.sort(
                Comparator.comparing(
                        Course::getName,
                        String.CASE_INSENSITIVE_ORDER
                )
        );

        for (Course course : sortedCourses) {
            courseBox.addItem(course);
        }

        courseBox.setSelectedItem(null);

        // Display course names while keeping Course objects in the dropdown.
        courseBox.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list,
                        value,
                        index,
                        isSelected,
                        cellHasFocus
                );

                if (value instanceof Course) {
                    Course course = (Course) value;
                    setText(course.getName());
                } else {
                    setText("No course assigned");
                }

                return this;
            }
        });

        // Dropdowns populated from enums.
        studyModeBox = new JComboBox<>(StudyMode.values());
        studyModeBox.setSelectedItem(StudyMode.FULL_TIME);

        genderBox = new JComboBox<>(Gender.values());
        genderBox.setSelectedItem(Gender.UNSPECIFIED);

        roleBox = new JComboBox<>(Role.values());
        roleBox.setSelectedItem(Role.STUDENT);

        activeBox = new JComboBox<>(ActiveStatus.values());
        activeBox.setSelectedItem(ActiveStatus.ACTIVE);

        passwordField = new JPasswordField(20);
        messageLabel = new JLabel(" ");

        JButton submitButton = new JButton("Create");

        // Build the form.
        JPanel formPanel = new JPanel(
                new GridLayout(0, 2, 10, 10)
        );

        formPanel.add(new JLabel("First name:"));
        formPanel.add(firstNameField);

        formPanel.add(new JLabel("Last name:"));
        formPanel.add(lastNameField);

        formPanel.add(new JLabel("Email address:"));
        formPanel.add(emailField);

        formPanel.add(new JLabel("Course:"));
        formPanel.add(courseBox);

        formPanel.add(new JLabel("Department:"));
        formPanel.add(departmentBox);

        formPanel.add(new JLabel("Role:"));
        formPanel.add(roleBox);

        formPanel.add(new JLabel("Gender (student):"));
        formPanel.add(genderBox);

        formPanel.add(new JLabel("Study mode (student):"));
        formPanel.add(studyModeBox);

        formPanel.add(new JLabel("Active:"));
        formPanel.add(activeBox);

        formPanel.add(new JLabel("Max modules (staff):"));
        formPanel.add(maxModulesField);

        formPanel.add(new JLabel("Weekly hours (staff):"));
        formPanel.add(weeklyHoursField);

        formPanel.add(new JLabel("Password:"));
        formPanel.add(passwordField);

        formPanel.add(new JLabel());
        formPanel.add(submitButton);

        // Keep the form at its preferred height.
        JPanel formContainer = new JPanel(new BorderLayout());
        formContainer.add(formPanel, BorderLayout.NORTH);

        this.add(heading, BorderLayout.NORTH);
        this.add(formContainer, BorderLayout.CENTER);
        this.add(messageLabel, BorderLayout.SOUTH);

        // Enable only the fields that apply to the selected role.
        roleBox.addActionListener(e -> updateRoleFields());
        updateRoleFields();

        submitButton.addActionListener(e -> attemptCreateUser());
    }

    private void updateRoleFields() {

        Role role = (Role) roleBox.getSelectedItem();

        studyModeBox.setEnabled(role == Role.STUDENT);
        genderBox.setEnabled(role == Role.STUDENT);

        weeklyHoursField.setEnabled(role == Role.STAFF);
        maxModulesField.setEnabled(role == Role.STAFF);

        courseBox.setEnabled(
                role == Role.STUDENT || role == Role.STAFF
        );
    }

    private void attemptCreateUser() {

        char[] password = passwordField.getPassword();
        messageLabel.setForeground(Color.RED);

        try {
            // Read ordinary text inputs.
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String email = emailField.getText().trim();

            // Read dropdown selections.
            String department =
                    (String) departmentBox.getSelectedItem();

            Role role =
                    (Role) roleBox.getSelectedItem();

            ActiveStatus active =
                    (ActiveStatus) activeBox.getSelectedItem();

            StudyMode studyMode =
                    (StudyMode) studyModeBox.getSelectedItem();

            Gender gender =
                    (Gender) genderBox.getSelectedItem();

            // Validate required inputs.
            if (firstName.isEmpty()
                    || lastName.isEmpty()
                    || email.isEmpty()
                    || password.length == 0) {

                throw new IllegalArgumentException(
                        "Please complete first name, last name, email and password."
                );
            }

            if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                throw new IllegalArgumentException(
                        "Please enter a valid email address."
                );
            }

            if (department == null) {
                throw new IllegalArgumentException(
                        "Please select a department."
                );
            }

            if (role == null || active == null) {
                throw new IllegalArgumentException(
                        "Please select a role and active status."
                );
            }

            if (role == Role.STUDENT
                    && (studyMode == null || gender == null)) {

                throw new IllegalArgumentException(
                        "Please select a study mode and gender option."
                );
            }

            // The dropdown displays the name; the user stores the code.
            Course selectedCourse =
                    (Course) courseBox.getSelectedItem();

            String courseCode = null;

            if (selectedCourse != null && role != Role.ADMIN) {
                courseCode = selectedCourse.getCode();
            }

            int weeklyHours = 0;
            int maxModules = 0;

            // Staff-specific validation.
            if (role == Role.STAFF) {

                weeklyHours = Integer.parseInt(
                        weeklyHoursField.getText().trim()
                );

                maxModules = Integer.parseInt(
                        maxModulesField.getText().trim()
                );

                if (weeklyHours < 0 || maxModules < 0) {
                    throw new IllegalArgumentException(
                            "Weekly hours and max modules cannot be negative."
                    );
                }
            }

            String passwordHash =
                    PasswordUtils.hashPassword(password);

            // Create the correct subclass for the selected role.
            User newUser = switch (role) {

                case STUDENT -> new Student(
                        newUserId,
                        firstName,
                        lastName,
                        email,
                        department,
                        passwordHash,
                        studyMode.name(),
                        gender.name(),
                        courseCode,
                        active
                );

                case STAFF -> new Staff(
                        newUserId,
                        firstName,
                        lastName,
                        email,
                        department,
                        passwordHash,
                        weeklyHours,
                        maxModules,
                        courseCode,
                        active
                );

                case ADMIN -> new Admin(
                        newUserId,
                        firstName,
                        lastName,
                        passwordHash,
                        email,
                        department,
                        active
                );
            };

            // MainFrame checks permission, saves to JSON and adds the completed user.
            onCreateUser.accept(newUser);

        } catch (NumberFormatException e) {

            messageLabel.setText(
                    "Weekly hours and maximum modules must be whole numbers."
            );

        } catch (IllegalArgumentException | SecurityException e) {

            messageLabel.setText(e.getMessage());

        } catch (UncheckedIOException e) {

            messageLabel.setText(e.getMessage());
            e.printStackTrace();

        } catch (GeneralSecurityException e) {

            messageLabel.setText(
                    "Unable to hash the password; user not created."
            );

            e.printStackTrace();

        } finally {

            Arrays.fill(password, '\0');
            passwordField.setText("");
        }
    }
}
