package main.java.university.model;

import main.java.university.model.Globals.Role;
import main.java.university.model.Globals.ActiveStatus;

/**
 * Represents an administrator in the university system.
 */
public class Admin extends User {

    /**
     * Creates an administrator with the supplied account details.
     *
     * @param id the user's identifier
     * @param firstName the user's first name
     * @param lastName the user's last name
     * @param password the password hash prepared before construction
     * @param email the user's email address
     * @param department the user's department name
     * @param active the account's active status
     */
    public Admin(int id, String firstName, String lastName, String password,
                 String email, String department, ActiveStatus active) {
        super(id, firstName, lastName, email, department, password, Role.ADMIN, active);
    }
}