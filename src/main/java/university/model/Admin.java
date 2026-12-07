package main.java.university.model;

import main.java.university.model.Globals.Role;
import main.java.university.model.Globals.ActiveStatus;

public class Admin extends User {

    public Admin(int id, String firstName, String lastName, String password,
                 String email, String department, ActiveStatus active) {
        super(id, firstName, lastName, password, email, department,
                Role.ADMIN, active);
    }
}