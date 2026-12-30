
package com.jobportal.ui;

import com.jobportal.config.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StudentInterviewFrame extends JFrame {

    private final int userId;
    private JTable interviewTable;
    private DefaultTableModel tableModel;

    public StudentInterviewFrame(int userId) {

        this.userId = userId;

        setTitle("My Interview Details");
        setSize(950, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel heading = new JLabel(
                "MY INTERVIEW DETAILS",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 23));
        heading.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        add(heading, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{
                        "Interview ID",
                        "Job Title",
                        "Interview Date",
                        "Interview Time",
                        "Mode",
                        "Meeting Link",
                        "Status",
                        "Result"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        interviewTable = new JTable(tableModel);
        add(new JScrollPane(interviewTable), BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh");

        refreshButton.addActionListener(e -> loadInterviews());

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(refreshButton);

        add(bottomPanel, BorderLayout.SOUTH);

        loadInterviews();

        setVisible(true);
    }

    private void loadInterviews() {

        tableModel.setRowCount(0);

        String sql =
                "SELECT i.interview_id, j.job_title, " +
                        "i.interview_date, i.interview_time, " +
                        "i.interview_mode, i.meeting_link, " +
                        "i.interview_status, i.result " +
                        "FROM interviews i " +
                        "JOIN applications a ON i.application_id = a.application_id " +
                        "JOIN students s ON a.student_id = s.student_id " +
                        "JOIN jobs j ON a.job_id = j.job_id " +
                        "WHERE s.user_id = ? " +
                        "ORDER BY i.interview_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                tableModel.addRow(new Object[]{
                        rs.getInt("interview_id"),
                        rs.getString("job_title"),
                        rs.getDate("interview_date"),
                        rs.getTime("interview_time"),
                        rs.getString("interview_mode"),
                        rs.getString("meeting_link"),
                        rs.getString("interview_status"),
                        rs.getString("result")
                });
            }

            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "No interview scheduled yet."
                );
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error loading interview details: " + e.getMessage()
            );
        }
    }
}
