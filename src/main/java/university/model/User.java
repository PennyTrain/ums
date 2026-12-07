package main.java.university.model;

import com.google.gson.annotations.SerializedName;

import main.java.university.model.Globals.Role;
import main.java.university.model.Globals.ActiveStatus;

public abstract class User {

    private int id;
//I use this to stay with naming conventions
    @SerializedName("first_name")
    private String firstName;

    @SerializedName("password_hash")
    private String passwordHash;

    @SerializedName("last_name")
    private String lastName;

    private String email, department;

    private Role role;
    private ActiveStatus active;

    public User(int id, String firstName, String lastName,
                String email, String department, String passwordHash,
                Role role, ActiveStatus active) {

        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.department = department;
        this.passwordHash = passwordHash;
        this.role = role;
        this.active = active;
    }

    public int getId() {
        return id;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getDepartment() {
        return department;
    }

    public Role getRole() {
        return role;
    }

    public ActiveStatus getActive() {
        return active;
    }

    public void setActive(ActiveStatus active) {
        this.active = active;
    }

    public boolean isActive() {
        return active == ActiveStatus.ACTIVE;
    }

    public String getPasswordHash() { return passwordHash; }

    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    @Override
    public String toString() {
        return id + ": " + getFullName()
                + " | " + role
                + " | " + active;
    }
}