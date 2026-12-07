package main.java.university.ui;

import javax.swing.*;
import java.awt.*;

// this should only be accessible by admin, and therefore only
// be able t see after user has logged in and role is established
public class CreateUserPanel extends JPanel {
    private JTextField firstNameField, lastNameField, emailField, courseCodeField, departmentField, roleField, genderField, typeField, activeField, weeklyHoursField, maxModulesField;
    private JPasswordField passwordField;
    private JLabel messsageLabel;
    private Runnable onCreateUserSuccess;

    public CreateUserPanel(Runnable onCreateUserSuccess) {
        this.onCreateUserSuccess = onCreateUserSuccess;
        this.setLayout(new BorderLayout(10, 15));
        this.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JLabel heading = new JLabel("University Login", SwingConstants.CENTER);
        heading.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        firstNameField = new JTextField(20);
        lastNameField = new JTextField(20);
        emailField = new JTextField(20);
        courseCodeField = new JTextField(20);
        departmentField = new JTextField(20);
        roleField = new JTextField(20);
        genderField = new JTextField(20);
        typeField = new JTextField(20);
        activeField = new JTextField(20);
        weeklyHoursField = new JTextField(20);
        maxModulesField = new JTextField(20);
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
        formPanel.add(roleField);
        formPanel.add(new JLabel("Gender: "));
        formPanel.add(genderField);
        formPanel.add(new JLabel("Type: "));
        formPanel.add(typeField);
        formPanel.add(new JLabel("Active: "));
        formPanel.add(activeField);
        formPanel.add(new JLabel("Max Modules: "));
        formPanel.add(maxModulesField);
        formPanel.add(new JLabel("Weekly Hours: "));
        formPanel.add(weeklyHoursField);


    }


}
