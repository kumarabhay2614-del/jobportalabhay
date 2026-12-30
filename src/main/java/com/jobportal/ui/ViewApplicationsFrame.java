
package com.jobportal.ui;

import com.jobportal.config.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ViewApplicationsFrame extends JFrame {

    private final int userId;
    private final DefaultTableModel tableModel;
    private final JTable applicationTable;

    public ViewApplicationsFrame(int userId) {

        this.userId = userId;

        setTitle("Job Portal - View Applications");
        setSize(1100, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);

        JLabel heading = new JLabel(
                "STUDENT JOB APPLICATIONS",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(new Color(25, 55, 100));
        heading.setBorder(
                BorderFactory.createEmptyBorder(20, 10, 20, 10)
        );

        String[] columns = {
                "Application ID",
                "Student Name",
                "Roll Number",
                "Branch",
                "CGPA",
                "Job Title",
                "Applied Date",
                "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        applicationTable = new JTable(tableModel);
        applicationTable.setRowHeight(28);
        applicationTable.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        applicationTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        JScrollPane scrollPane = new JScrollPane(applicationTable);

        JButton refreshButton = createButton("Refresh");
        JButton shortlistButton = createButton("Shortlist");
        JButton rejectButton = createButton("Reject");

        refreshButton.addActionListener(e -> loadApplications());

        shortlistButton.addActionListener(e ->
                updateApplicationStatus("SHORTLISTED")
        );

        rejectButton.addActionListener(e ->
                updateApplicationStatus("REJECTED")
        );

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(Color.WHITE);

        bottomPanel.add(refreshButton);
        bottomPanel.add(shortlistButton);
        bottomPanel.add(rejectButton);

        mainPanel.add(heading, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        loadApplications();

        setVisible(true);
    }

    private void loadApplications() {

        tableModel.setRowCount(0);

        String sql =
                "SELECT a.application_id, u.full_name, " +
                        "s.roll_number, s.branch, s.cgpa, " +
                        "j.job_title, a.applied_at, a.status " +
                        "FROM applications a " +
                        "JOIN students s ON a.student_id = s.student_id " +
                        "JOIN users u ON s.user_id = u.user_id " +
                        "JOIN jobs j ON a.job_id = j.job_id " +
                        "JOIN companies c ON j.company_id = c.company_id " +
                        "WHERE c.user_id = ? " +
                        "ORDER BY a.applied_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Object[] row = {
                            rs.getInt("application_id"),
                            rs.getString("full_name"),
                            rs.getString("roll_number"),
                            rs.getString("branch"),
                            rs.getObject("cgpa"),
                            rs.getString("job_title"),
                            rs.getTimestamp("applied_at"),
                            rs.getString("status")
                    };

                    tableModel.addRow(row);
                }
            }

            if (tableModel.getRowCount() == 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "No applications received for your jobs yet."
                );
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error loading applications: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }

    private void updateApplicationStatus(String status) {

        int selectedRow = applicationTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a student application first."
            );

            return;
        }

        int applicationId = (int) tableModel.getValueAt(
                selectedRow, 0
        );

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to mark this application as "
                        + status + "?",
                "Confirm Status",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql =
                "UPDATE applications a " +
                        "JOIN jobs j ON a.job_id = j.job_id " +
                        "JOIN companies c ON j.company_id = c.company_id " +
                        "SET a.status = ? " +
                        "WHERE a.application_id = ? AND c.user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, applicationId);
            ps.setInt(3, userId);

            int result = ps.executeUpdate();

            if (result > 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Application status updated to " + status
                );

                loadApplications();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Application status could not be updated."
                );
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Database Error: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(new Color(40, 100, 170));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);

        return button;
    }
}
