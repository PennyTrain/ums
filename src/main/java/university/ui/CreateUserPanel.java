package main.java.university.ui;

import main.java.university.model.User;
import main.java.university.model.Student;
import main.java.university.model.Staff;
import main.java.university.model.Admin;
import main.java.university.model.Globals.Role;
import main.java.university.model.Globals.ActiveStatus;
import main.java.university.security.PasswordUtils;

import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.function.Consumer;
import javax.swing.*;
import java.awt.*;

// this should only be accessible by admin, and therefore only
// be able t see after user has logged in and role is established
public class CreateUserPanel extends JPanel {
    private JTextField firstNameField, lastNameField, emailField;
    private JTextField courseCodeField, departmentField;
    private JTextField genderField, typeField;
    private JTextField weeklyHoursField, maxModulesField;

    private JComboBox<Role> roleBox;
    private JComboBox<ActiveStatus> activeBox;

    private JPasswordField passwordField;
    private JLabel messageLabel;

    private int newUserId;
    private Consumer<User> onCreateUser;

    public CreateUserPanel(int newUserId,
                           Consumer<User> onCreateUser) {

        this.newUserId = newUserId;
        this.onCreateUser = onCreateUser;
        this.setLayout(new BorderLayout(10, 15));
        this.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("Create user", SwingConstants.CENTER);
        heading.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));

        // norm text inputs
        firstNameField = new JTextField(20);
        lastNameField = new JTextField(20);
        emailField = new JTextField(20);
        courseCodeField = new JTextField(20);
        departmentField = new JTextField(20);
        genderField = new JTextField(20);
        typeField = new JTextField(20);
        weeklyHoursField = new JTextField(20);
        maxModulesField = new JTextField(20);

        // for drop down
        roleBox = new JComboBox<>(Role.values());
        roleBox.setSelectedItem(Role.STUDENT);
        activeBox = new JComboBox<>(ActiveStatus.values());
        activeBox.setSelectedItem(ActiveStatus.ACTIVE);

        JButton submitButton = new JButton("Create");
        JPanel formPanel = new JPanel(new GridLayout(0,2,10,10));
        formPanel.add(new JLabel("First name: "));
        formPanel.add(firstNameField);
        formPanel.add(new JLabel("Last name: "));
        formPanel.add(lastNameField);
        formPanel.add(new JLabel("Email address: "));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Course Code: "));
        formPanel.add(courseCodeField);
        formPanel.add(new JLabel("Department: "));
        formPanel.add(departmentField);
        formPanel.add(new JLabel("Role: "));
        formPanel.add(roleBox);
        formPanel.add(new JLabel("Gender: "));
        formPanel.add(genderField);
        formPanel.add(new JLabel("Type: "));
        formPanel.add(typeField);
        formPanel.add(new JLabel("Active: "));
        formPanel.add(activeBox);
        formPanel.add(new JLabel("Max Modules: "));
        formPanel.add(maxModulesField);
        formPanel.add(new JLabel("Weekly Hours: "));
        formPanel.add(weeklyHoursField);
        passwordField = new JPasswordField(20);
        messageLabel = new JLabel(" ");
        formPanel.add(new JLabel("Password:"));
        formPanel.add(passwordField);
        formPanel.add(new JLabel());
        formPanel.add(submitButton);

        JPanel formContainer = new JPanel(new BorderLayout());
        formContainer.add(formPanel, BorderLayout.NORTH);
        this.add(heading, BorderLayout.NORTH);
        this.add(formContainer, BorderLayout.CENTER);
        this.add(messageLabel, BorderLayout.SOUTH);
        submitButton.addActionListener(e -> attemptCreateUser());
    }

    private void attemptCreateUser() {
        char[] password = passwordField.getPassword();
        messageLabel.setForeground(Color.RED);
        // get form inp
        try {
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String email = emailField.getText().trim();
            String department = departmentField.getText().trim();
            String courseCode = courseCodeField.getText().trim();

            if (courseCode.isEmpty()) {
                courseCode = null;
            }

            Role role = (Role) roleBox.getSelectedItem();
            ActiveStatus active = (ActiveStatus) activeBox.getSelectedItem();

            if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() || password.length == 0) {
                throw new IllegalArgumentException(
                        "Please complete first name, last name, email and password"
                );
            }

            if (!email.matches("^[^\\\\s@]+@[^\\\\s@]+\\\\.[^\\\\s@]+$")) {
                throw new IllegalArgumentException(
                        "Please enter valid email address"
                );
            }

            int weeklyHours = 0;
            int maxModules = 0;

            if (role == Role.STAFF) {
                weeklyHours = Integer.parseInt(
                        weeklyHoursField.getText().trim()
                );
                maxModules = Integer.parseInt(
                        maxModulesField.getText().trim()
                );

                if (weeklyHours < 0 || maxModules < 0) {
                    throw new IllegalArgumentException(
                            "Weekly hours and max modules cannot be negative"
                    );
                }
            }
            String passwordHash = PasswordUtils.hashPassword(password);
            User newUser = switch (role) {
                case STUDENT -> new Student(
                        newUserId,
                        firstName,
                        lastName,
                        email,
                        department,
                        passwordHash,
                        typeField.getText().trim(),
                        genderField.getText().trim(),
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
                        maxModules,
                        weeklyHours,
                        courseCode,
                        active
                );

                case ADMIN -> new Admin(
                        newUserId,
                        firstName,
                        lastName,
                        email,
                        passwordHash,
                        department,
                        active
                );
            };
            onCreateUser.accept(newUser);
        } catch (NumberFormatException e) {
            messageLabel.setText("Weekly hours and maximum modules must be whole numbers");
        } catch (IllegalArgumentException | SecurityException e) {
            messageLabel.setText(e.getMessage());
        } catch (GeneralSecurityException e) {
            messageLabel.setText(
                    "Unable to hash the password, user not created."
            );
            e.printStackTrace();
        } finally {
            Arrays.fill(password, '\0');
            passwordField.setText("");
        }

    }


}
