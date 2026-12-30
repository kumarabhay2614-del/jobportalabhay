
package com.jobportal.ui;

import com.jobportal.config.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MyApplicationsFrame extends JFrame {

    private final int userId;
    private final DefaultTableModel tableModel;

    public MyApplicationsFrame(int userId) {

        this.userId = userId;

        setTitle("My Applications");
        setSize(900, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);

        JLabel heading = new JLabel(
                "MY JOB APPLICATIONS",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setForeground(new Color(25, 55, 100));
        heading.setBorder(
                BorderFactory.createEmptyBorder(20, 10, 20, 10)
        );

        String[] columns = {
                "Application ID",
                "Job Title",
                "Company Name",
                "Applied Date",
                "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable applicationTable = new JTable(tableModel);
        applicationTable.setRowHeight(30);
        applicationTable.setFont(new Font("Arial", Font.PLAIN, 14));
        applicationTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        JScrollPane scrollPane = new JScrollPane(applicationTable);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadApplications());

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(refreshButton);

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
                "SELECT a.application_id, j.job_title, " +
                        "c.company_name, a.applied_at, a.status " +
                        "FROM applications a " +
                        "JOIN students s ON a.student_id = s.student_id " +
                        "JOIN jobs j ON a.job_id = j.job_id " +
                        "LEFT JOIN companies c ON j.company_id = c.company_id " +
                        "WHERE s.user_id = ? " +
                        "ORDER BY a.applied_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Object[] row = {
                            rs.getInt("application_id"),
                            rs.getString("job_title"),
                            rs.getString("company_name"),
                            rs.getTimestamp("applied_at"),
                            rs.getString("status")
                    };

                    tableModel.addRow(row);
                }
            }

            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "You have not applied for any jobs yet."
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
}
