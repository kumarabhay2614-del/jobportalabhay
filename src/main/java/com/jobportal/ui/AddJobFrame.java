
package com.jobportal.ui;

import com.jobportal.config.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AddJobFrame extends JFrame {

    private final int userId;

    private JTextField titleField;
    private JTextArea descriptionArea;
    private JTextField cgpaField;
    private JTextField branchField;
    private JTextField salaryField;
    private JTextField locationField;

    public AddJobFrame(int userId) {

        this.userId = userId;

        setTitle("Add New Job");
        setSize(600, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(7, 2, 10, 15));
        panel.setBorder(
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        titleField = new JTextField();
        descriptionArea = new JTextArea(4, 20);
        cgpaField = new JTextField();
        branchField = new JTextField();
        salaryField = new JTextField();
        locationField = new JTextField();

        JButton saveButton = new JButton("Post Job");
        JButton closeButton = new JButton("Close");

        panel.add(new JLabel("Job Title:"));
        panel.add(titleField);

        panel.add(new JLabel("Description:"));
        panel.add(new JScrollPane(descriptionArea));

        panel.add(new JLabel("Minimum CGPA:"));
        panel.add(cgpaField);

        panel.add(new JLabel("Allowed Branch:"));
        panel.add(branchField);

        panel.add(new JLabel("Salary Package (INR):"));
        panel.add(salaryField);

        panel.add(new JLabel("Job Location:"));
        panel.add(locationField);

        panel.add(saveButton);
        panel.add(closeButton);

        add(panel);

        saveButton.addActionListener(e -> saveJob());
        closeButton.addActionListener(e -> dispose());

        setVisible(true);
    }

    private void saveJob() {

        String title = titleField.getText().trim();
        String description = descriptionArea.getText().trim();
        String branch = branchField.getText().trim();
        String location = locationField.getText().trim();

        if (title.isEmpty() || branch.isEmpty()
                || location.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill all required fields."
            );
            return;
        }

        double cgpa;
        double salary;

        try {
            cgpa = Double.parseDouble(cgpaField.getText().trim());
            salary = Double.parseDouble(salaryField.getText().trim());

            if (cgpa < 0 || cgpa > 10 || salary < 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Enter valid CGPA (0-10) and salary."
            );
            return;
        }

        String sql = "INSERT INTO jobs "
                + "(company_id, job_title, description, minimum_cgpa, "
                + "allowed_branch, salary_package, job_location, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, 'APPROVED')";

        try (Connection con = DBConnection.getConnection()) {

            String companySql =
                    "SELECT company_id FROM companies WHERE user_id = ?";

            int companyId;

            try (PreparedStatement companyPs =
                         con.prepareStatement(companySql)) {

                companyPs.setInt(1, userId);

                ResultSet rs = companyPs.executeQuery();

                if (!rs.next()) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Please create your Company Profile first."
                    );
                    return;
                }

                companyId = rs.getInt("company_id");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, companyId);
                ps.setString(2, title);
                ps.setString(3, description);
                ps.setDouble(4, cgpa);
                ps.setString(5, branch);
                ps.setDouble(6, salary);
                ps.setString(7, location);

                ps.executeUpdate();

                JOptionPane.showMessageDialog(
                        this,
                        "Job Posted Successfully!"
                );

                clearFields();
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Database Error: " + e.getMessage()
            );
        }
    }

    private void clearFields() {
        titleField.setText("");
        descriptionArea.setText("");
        cgpaField.setText("");
        branchField.setText("");
        salaryField.setText("");
        locationField.setText("");
    }
}
