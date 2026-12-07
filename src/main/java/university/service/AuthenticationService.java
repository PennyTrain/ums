package main.java.university.service;
import main.java.university.security.PasswordUtils;
import main.java.university.model.User;

import java.security.GeneralSecurityException;
import java.util.ArrayList;

public class AuthenticationService {
    private final ArrayList<User> users;

    public AuthenticationService(ArrayList<User> users) {
        this.users = users;
    }

    public User login(String email, char[] password) throws GeneralSecurityException {
        if (email == null || password == null || password.length == 0) { return null; }
        String enteredEmail = email.trim();
        for (User user : users) {
            if (user.getEmail() != null && user.getEmail().equalsIgnoreCase(enteredEmail)) {
                if (!user.isActive()) { return null; }
                boolean passwordMatches = PasswordUtils.verifyPassword(
                        password,
                        user.getPasswordHash()
                );
                if (passwordMatches) { return user; }
                return null;
            }
        }
        return null;
    }
}
