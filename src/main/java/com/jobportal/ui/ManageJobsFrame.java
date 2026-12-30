
package com.jobportal.ui;

import com.jobportal.config.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ManageJobsFrame extends JFrame {

    private final int userId;
    private JTable jobTable;
    private DefaultTableModel model;

    public ManageJobsFrame(int userId) {

        this.userId = userId;

        setTitle("Manage Jobs - Recruiter");
        setSize(1100, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Heading
        JLabel heading = new JLabel(
                "MANAGE JOBS",
                JLabel.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(new Color(25, 55, 95));

        heading.setBorder(
                BorderFactory.createEmptyBorder(20, 10, 20, 10)
        );

        add(heading, BorderLayout.NORTH);

        // Table columns
        String[] columns = {
                "Job ID",
                "Job Title",
                "Description",
                "Minimum CGPA",
                "Allowed Branch",
                "Salary",
                "Location",
                "Status"
        };

        model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        jobTable = new JTable(model);
        jobTable.setRowHeight(28);
        jobTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        add(new JScrollPane(jobTable), BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 15)
        );

        JButton refreshButton = new JButton("Refresh");
        JButton updateButton = new JButton("Update Job");
        JButton closeButton = new JButton("Close Job");

        buttonPanel.add(refreshButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(closeButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Button actions
        refreshButton.addActionListener(e -> loadJobs());

        updateButton.addActionListener(e -> updateJob());

        closeButton.addActionListener(e -> closeJob());

        loadJobs();

        setVisible(true);
    }

    // Load recruiter jobs
    private void loadJobs() {

        model.setRowCount(0);

        String sql =
                "SELECT j.job_id, j.job_title, j.description, " +
                        "j.minimum_cgpa, j.allowed_branch, " +
                        "j.salary_package, j.job_location, j.status " +
                        "FROM jobs j " +
                        "JOIN companies c ON j.company_id = c.company_id " +
                        "WHERE c.user_id = ? " +
                        "ORDER BY j.job_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                model.addRow(new Object[]{
                        rs.getInt("job_id"),
                        rs.getString("job_title"),
                        rs.getString("description"),
                        rs.getBigDecimal("minimum_cgpa"),
                        rs.getString("allowed_branch"),
                        rs.getBigDecimal("salary_package"),
                        rs.getString("job_location"),
                        rs.getString("status")
                });
            }

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Error loading jobs: " + e.getMessage()
            );
        }
    }

    // Update job
    private void updateJob() {

        int selectedRow = jobTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a job first."
            );

            return;
        }

        int jobId = Integer.parseInt(
                model.getValueAt(selectedRow, 0).toString()
        );

        JTextField titleField = new JTextField(
                model.getValueAt(selectedRow, 1).toString()
        );

        JTextArea descriptionArea = new JTextArea(
                model.getValueAt(selectedRow, 2) == null
                        ? ""
                        : model.getValueAt(selectedRow, 2).toString(),
                4, 25
        );

        JTextField cgpaField = new JTextField(
                model.getValueAt(selectedRow, 3) == null
                        ? "0.00"
                        : model.getValueAt(selectedRow, 3).toString()
        );

        JTextField branchField = new JTextField(
                model.getValueAt(selectedRow, 4) == null
                        ? ""
                        : model.getValueAt(selectedRow, 4).toString()
        );

        JTextField salaryField = new JTextField(
                model.getValueAt(selectedRow, 5) == null
                        ? "0"
                        : model.getValueAt(selectedRow, 5).toString()
        );

        JTextField locationField = new JTextField(
                model.getValueAt(selectedRow, 6) == null
                        ? ""
                        : model.getValueAt(selectedRow, 6).toString()
        );

        String[] statuses = {
                "PENDING",
                "APPROVED",
                "REJECTED",
                "CLOSED"
        };

        JComboBox<String> statusBox =
                new JComboBox<>(statuses);

        String currentStatus =
                model.getValueAt(selectedRow, 7).toString();

        statusBox.setSelectedItem(currentStatus);

        JPanel panel = new JPanel(
                new GridLayout(0, 2, 8, 8)
        );

        panel.add(new JLabel("Job Title:"));
        panel.add(titleField);

        panel.add(new JLabel("Description:"));
        panel.add(new JScrollPane(descriptionArea));

        panel.add(new JLabel("Minimum CGPA:"));
        panel.add(cgpaField);

        panel.add(new JLabel("Allowed Branch:"));
        panel.add(branchField);

        panel.add(new JLabel("Salary Package:"));
        panel.add(salaryField);

        panel.add(new JLabel("Job Location:"));
        panel.add(locationField);

        panel.add(new JLabel("Job Status:"));
        panel.add(statusBox);

        int choice = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Update Job Details",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String title = titleField.getText().trim();
            String description = descriptionArea.getText().trim();
            double cgpa = Double.parseDouble(cgpaField.getText().trim());
            String branch = branchField.getText().trim();
            double salary = Double.parseDouble(salaryField.getText().trim());
            String location = locationField.getText().trim();
            String status = statusBox.getSelectedItem().toString();

            if (title.isEmpty()) {
                throw new IllegalArgumentException(
                        "Job title is required."
                );
            }

            if (!Double.isFinite(cgpa)
                    || cgpa < 0 || cgpa > 10
                    || !Double.isFinite(salary)
                    || salary < 0) {

                throw new IllegalArgumentException(
                        "Enter valid CGPA (0-10) and salary."
                );
            }

            String sql =
                    "UPDATE jobs j " +
                            "JOIN companies c ON j.company_id = c.company_id " +
                            "SET j.job_title = ?, j.description = ?, " +
                            "j.minimum_cgpa = ?, j.allowed_branch = ?, " +
                            "j.salary_package = ?, j.job_location = ?, " +
                            "j.status = ? " +
                            "WHERE j.job_id = ? AND c.user_id = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, title);
                ps.setString(2, description);
                ps.setDouble(3, cgpa);
                ps.setString(4, branch);
                ps.setDouble(5, salary);
                ps.setString(6, location);
                ps.setString(7, status);
                ps.setInt(8, jobId);
                ps.setInt(9, userId);

                int result = ps.executeUpdate();

                if (result > 0) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Job updated successfully!"
                    );

                    loadJobs();

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "Job could not be updated."
                    );
                }
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter valid numeric values."
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage()
            );

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Database error: " + e.getMessage()
            );
        }
    }

    // Close job instead of deleting it
    private void closeJob() {

        int selectedRow = jobTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a job first."
            );

            return;
        }

        int jobId = Integer.parseInt(
                model.getValueAt(selectedRow, 0).toString()
        );

        String currentStatus =
                model.getValueAt(selectedRow, 7).toString();

        if ("CLOSED".equalsIgnoreCase(currentStatus)) {

            JOptionPane.showMessageDialog(
                    this,
                    "This job is already closed."
            );

            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to close this job?",
                "Confirm Close Job",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        String sql =
                "UPDATE jobs j " +
                        "JOIN companies c ON j.company_id = c.company_id " +
                        "SET j.status = 'CLOSED' " +
                        "WHERE j.job_id = ? AND c.user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, jobId);
            ps.setInt(2, userId);

            int result = ps.executeUpdate();

            if (result > 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Job closed successfully!"
                );

                loadJobs();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Job could not be closed."
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Database error: " + e.getMessage()
            );
        }
    }
}
