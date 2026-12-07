package main.java.university.ui;

import main.java.university.service.AuthenticationService;
import main.java.university.model.User;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.security.GeneralSecurityException;
import java.util.function.Consumer;

public class LoginPanel extends JPanel {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel messageLabel;
    private AuthenticationService authenticationService;
    private Consumer<User> onLoginSuccess;

    public LoginPanel(AuthenticationService authenticationService,
                      Consumer<User> onLoginSuccess) {
        this.authenticationService = authenticationService;
        this.onLoginSuccess = onLoginSuccess;
        this.setLayout(new BorderLayout(10, 15));
        this.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel heading = new JLabel("University Login", SwingConstants.CENTER);
        heading.setFont(
                new Font(Font.SANS_SERIF, Font.BOLD, 20)
        );

        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);
        messageLabel = new JLabel(" ");

        JButton submitButton = new JButton("Login");

        JPanel formPanel = new JPanel(
                new GridLayout(0, 2, 10, 10)
        );

        formPanel.add(new JLabel("Email:"));
        formPanel.add(usernameField);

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

        submitButton.addActionListener(e -> attemptLogin());

        passwordField.addActionListener(e -> attemptLogin());
    }

    private void attemptLogin() {

        String email = usernameField.getText().trim();
        char[] password = passwordField.getPassword();

        messageLabel.setForeground(Color.RED);

        try {
            if (email.isEmpty() || password.length == 0) {
                messageLabel.setText("Please enter your email and password.");
                return;
            }

            User user = authenticationService.login(email, password);

            if (user == null) {
                messageLabel.setText("Unable to log in. Check your email and password.");
                return;
            }

            onLoginSuccess.accept(user);

        } catch (GeneralSecurityException e) {

            messageLabel.setText("Unable to check your login. Please try again.");
            e.printStackTrace();

        } finally {

            Arrays.fill(password, '\0');
            passwordField.setText("");
        }
    }
}