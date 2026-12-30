
package com.jobportal.ui;

import com.jobportal.model.User;
import com.jobportal.service.AuthService;

import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JFrame {

    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JComboBox<String> roleBox;

    private final AuthService authService = new AuthService();

    public RegisterFrame() {

        setTitle("Job Portal - Registration");
        setSize(450, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(7, 2, 10, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel title = new JLabel("Create Your Account");
        title.setFont(new Font("Arial", Font.BOLD, 22));

        nameField = new JTextField();
        emailField = new JTextField();
        passwordField = new JPasswordField();
        confirmPasswordField = new JPasswordField();

        roleBox = new JComboBox<>(
                new String[]{"STUDENT", "RECRUITER"}
        );

        JButton registerButton = new JButton("Register");
        JButton clearButton = new JButton("Clear");

        panel.add(title);
        panel.add(new JLabel(""));
        panel.add(new JLabel("Full Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Email:"));
        panel.add(emailField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(new JLabel("Confirm Password:"));
        panel.add(confirmPasswordField);
        panel.add(new JLabel("Register As:"));
        panel.add(roleBox);
        panel.add(registerButton);
        panel.add(clearButton);

        add(panel);

        registerButton.addActionListener(e -> registerUser());
        clearButton.addActionListener(e -> clearFields());

        setVisible(true);
    }

    private void registerUser() {

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword =
                new String(confirmPasswordField.getPassword());

        String role = (String) roleBox.getSelectedItem();

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(
                    this, "Passwords do not match!"
            );
            return;
        }

        User user = new User(name, email, password, role);

        boolean success = authService.registerUser(user);

        if (success) {
            JOptionPane.showMessageDialog(
                    this, "Registration Successful!"
            );
            clearFields();
        } else {
            JOptionPane.showMessageDialog(
                    this, "Registration Failed! Check your details."
            );
        }
    }

    private void clearFields() {
        nameField.setText("");
        emailField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
        roleBox.setSelectedIndex(0);
    }
}
