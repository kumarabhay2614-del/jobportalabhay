
package com.jobportal.ui;

import com.jobportal.config.DBConnection;
import com.jobportal.dao.InterviewDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ManageInterviewResultsFrame extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    private int userId;

    public ManageInterviewResultsFrame(int userId) {

        this.userId = userId;

        setTitle("Manage Interview Results");
        setSize(1000, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        model = new DefaultTableModel(
                new String[]{
                        "Interview ID",
                        "Student Name",
                        "Roll Number",
                        "Job Title",
                        "Interview Date",
                        "Interview Time",
                        "Mode",
                        "Result"
                }, 0
        );

        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        JButton selectedButton = new JButton("Mark Selected");
        JButton rejectedButton = new JButton("Mark Rejected");
        JButton refreshButton = new JButton("Refresh");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(selectedButton);
        buttonPanel.add(rejectedButton);
        buttonPanel.add(refreshButton);

        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        selectedButton.addActionListener(e -> updateResult("SELECTED"));
        rejectedButton.addActionListener(e -> updateResult("REJECTED"));
        refreshButton.addActionListener(e -> loadInterviews());

        loadInterviews();

        setVisible(true);
    }

    private void loadInterviews() {

        model.setRowCount(0);

        String sql = "SELECT i.interview_id, u.full_name, "
                + "s.roll_number, j.job_title, "
                + "i.interview_date, i.interview_time, "
                + "i.interview_mode, i.result "
                + "FROM interviews i "
                + "JOIN applications a ON i.application_id = a.application_id "
                + "JOIN students s ON a.student_id = s.student_id "
                + "JOIN users u ON s.user_id = u.user_id "
                + "JOIN jobs j ON a.job_id = j.job_id "
                + "JOIN companies c ON j.company_id = c.company_id "
                + "WHERE c.user_id = ? "
                + "ORDER BY i.interview_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                model.addRow(new Object[]{
                        rs.getInt("interview_id"),
                        rs.getString("full_name"),
                        rs.getString("roll_number"),
                        rs.getString("job_title"),
                        rs.getDate("interview_date"),
                        rs.getTime("interview_time"),
                        rs.getString("interview_mode"),
                        rs.getString("result")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Error loading interviews: " + e.getMessage()
            );
        }
    }

    private void updateResult(String result) {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an interview first!"
            );
            return;
        }

        int interviewId = Integer.parseInt(
                model.getValueAt(selectedRow, 0).toString()
        );

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to mark this student as "
                        + result + "?",
                "Confirm Result",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        boolean updated = new InterviewDAO()
                .updateInterviewResult(interviewId, result);

        if (updated) {
            JOptionPane.showMessageDialog(
                    this,
                    "Interview result updated successfully!"
            );

            loadInterviews();

        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to update interview result!"
            );
        }
    }
}
