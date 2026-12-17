package main.java.university.ui;

import main.java.university.model.User;
import main.java.university.service.AuthenticationService;
import javax.swing.*;
import java.awt.*;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.function.Consumer;

/** Collects credentials and passes the authenticated user back to the frame. */
public class LoginPanel extends JPanel {

    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JLabel messageLabel;
    private final AuthenticationService authenticationService;
    private final Consumer<User> onLoginSuccess;

    public LoginPanel(AuthenticationService authenticationService, Consumer<User> onLoginSuccess) {
        this.authenticationService = authenticationService;
        this.onLoginSuccess = onLoginSuccess;
        setLayout(new GridBagLayout());
        setBackground(UiTheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(32, 24, 32, 24));

        JPanel card = UiTheme.card(new BorderLayout(0, 24));
        card.setPreferredSize(new Dimension(440, 480));
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(UiTheme.label("University Course Management", Font.BOLD, 13, UiTheme.ACCENT));
        heading.add(Box.createVerticalStrut(14));
        heading.add(UiTheme.label("Welcome back", Font.BOLD, 28, UiTheme.INK));
        heading.add(Box.createVerticalStrut(8));
        heading.add(UiTheme.label("Sign in with your university account.", Font.PLAIN, 14, UiTheme.MUTED));

        usernameField = new JTextField(24);
        passwordField = new JPasswordField(24);
        UiTheme.styleInput(usernameField);
        UiTheme.styleInput(passwordField);
        JLabel emailLabel = UiTheme.label("Email address", Font.BOLD, 13, UiTheme.INK);
        JLabel passwordLabel = UiTheme.label("Password", Font.BOLD, 13, UiTheme.INK);
        emailLabel.setLabelFor(usernameField);
        passwordLabel.setLabelFor(passwordField);
        JButton submitButton = UiTheme.primaryButton("Sign in");
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(0, 0, 7, 0);
        c.gridy = 0; form.add(emailLabel, c);
        c.gridy = 1; c.insets = new Insets(0, 0, 17, 0); form.add(usernameField, c);
        c.gridy = 2; c.insets = new Insets(0, 0, 7, 0); form.add(passwordLabel, c);
        c.gridy = 3; c.insets = new Insets(0, 0, 21, 0); form.add(passwordField, c);
        c.gridy = 4; c.insets = new Insets(0, 0, 0, 0); form.add(submitButton, c);

        messageLabel = UiTheme.label(" ", Font.PLAIN, 12, UiTheme.ERROR);
        card.add(heading, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(messageLabel, BorderLayout.SOUTH);
        add(card);
        submitButton.addActionListener(e -> attemptLogin());
        usernameField.addActionListener(e -> passwordField.requestFocusInWindow());
        passwordField.addActionListener(e -> attemptLogin());
    }

    private void attemptLogin() {
        String email = usernameField.getText().trim();
        char[] password = passwordField.getPassword();
        try {
            if (email.isEmpty() || password.length == 0) {
                messageLabel.setText("Enter your email address and password.");
                return;
            }
            User user = authenticationService.login(email, password);
            if (user == null) {
                messageLabel.setText("Unable to sign in. Check your email and password.");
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
