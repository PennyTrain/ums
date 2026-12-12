package main.java.university.model;

import main.java.university.model.Globals.Role;
import main.java.university.model.Globals.ActiveStatus;

/**
 * Represents an administrator in the university system.
 *
 * <p>Inherits common account details from {@link User} and assigns
 * the {@link Role#ADMIN} role when constructed.</p>
 */
public class Admin extends User {

    /**
     * Creates an administrator with the supplied account details.
     *
     * @param id the user's identifier
     * @param firstName the user's first name
     * @param lastName the user's last name
     * @param password the password hash to store; hashing is performed
     *                 before calling this constructor
     * @param email the user's email address
     * @param department the user's department name
     * @param active the account's active status
     */
    public Admin(int id, String firstName, String lastName, String password,
                 String email, String department, ActiveStatus active) {

        super(id, firstName, lastName, password, email, department,
                Role.ADMIN, active);
    }
}