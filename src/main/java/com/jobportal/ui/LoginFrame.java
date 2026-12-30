
package com.jobportal.ui;

import com.jobportal.dao.UserDAO;
import com.jobportal.model.User;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;

    private final UserDAO userDAO = new UserDAO();

    public LoginFrame() {

        setTitle("Job Portal - Login");
        setSize(420, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 15));

        panel.setBorder(
                BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        emailField = new JTextField();
        passwordField = new JPasswordField();

        JButton loginButton = new JButton("Login");
        JButton clearButton = new JButton("Clear");
        JButton registerButton = new JButton("Register");

        panel.add(new JLabel("Email:"));
        panel.add(emailField);

        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        panel.add(loginButton);
        panel.add(clearButton);

        panel.add(new JLabel("New User?"));
        panel.add(registerButton);

        add(panel);

        loginButton.addActionListener(e -> loginUser());
        clearButton.addActionListener(e -> clearFields());

        registerButton.addActionListener(e -> {
            new RegisterFrame();
            dispose();
        });

        setVisible(true);
    }

    private void loginUser() {

        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter email and password."
            );
            return;
        }

        User user = userDAO.loginUser(email, password);

        if (user != null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Login Successful! Welcome " + user.getFullName()
            );

            if ("STUDENT".equalsIgnoreCase(user.getRole())) {

                new StudentDashboard(user.getUserId());
                dispose();

            } else if ("RECRUITER".equalsIgnoreCase(user.getRole())) {

                new RecruiterDashboard(user.getUserId());
                dispose();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Unknown user role: " + user.getRole()
                );
            }

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid Email or Password!"
            );
        }
    }

    private void clearFields() {
        emailField.setText("");
        passwordField.setText("");
    }
}
