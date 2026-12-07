package main.java.university;

import main.java.university.Globals.Role;
import main.java.university.Globals.ActiveStatus;

public class Admin extends User {

    public Admin(int id, String firstName, String lastName, String password,
                 String email, String department, ActiveStatus active) {
        super(id, firstName, lastName, password, email, department,
                Role.ADMIN, active);
    }
}