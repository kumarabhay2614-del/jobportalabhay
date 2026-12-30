
package com.jobportal.ui;

import com.jobportal.config.DBConnection;
import com.jobportal.dao.InterviewDAO;
import com.jobportal.model.Interview;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ScheduleInterviewFrame extends JFrame {

    private final int userId;

    private JTable applicationTable;
    private DefaultTableModel tableModel;

    private JTextField dateField;
    private JTextField timeField;
    private JComboBox<String> modeBox;
    private JTextField linkField;

    public ScheduleInterviewFrame(int userId) {

        this.userId = userId;

        setTitle("Schedule Student Interview");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JLabel heading = new JLabel(
                "Schedule Interview for Shortlisted Students",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 22));
        add(heading, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{
                        "Application ID",
                        "Student Name",
                        "Roll Number",
                        "Job Title",
                        "Status"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        applicationTable = new JTable(tableModel);
        applicationTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        add(new JScrollPane(applicationTable), BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        );

        dateField = new JTextField();
        timeField = new JTextField();

        modeBox = new JComboBox<>(
                new String[]{"Online", "Offline"}
        );

        linkField = new JTextField();

        formPanel.add(new JLabel("Interview Date (YYYY-MM-DD):"));
        formPanel.add(dateField);

        formPanel.add(new JLabel("Interview Time (HH:MM:SS):"));
        formPanel.add(timeField);

        formPanel.add(new JLabel("Interview Mode:"));
        formPanel.add(modeBox);

        formPanel.add(new JLabel("Meeting Link (if Online):"));
        formPanel.add(linkField);

        JButton scheduleButton = new JButton("Schedule Interview");
        JButton refreshButton = new JButton("Refresh Applications");

        formPanel.add(scheduleButton);
        formPanel.add(refreshButton);

        add(formPanel, BorderLayout.SOUTH);

        scheduleButton.addActionListener(e -> scheduleInterview());

        refreshButton.addActionListener(e -> loadApplications());

        loadApplications();

        setVisible(true);
    }

    private void loadApplications() {

        tableModel.setRowCount(0);

        String sql =
                "SELECT a.application_id, u.full_name, " +
                        "s.roll_number, j.job_title, a.status " +
                        "FROM applications a " +
                        "JOIN students s ON a.student_id = s.student_id " +
                        "JOIN users u ON s.user_id = u.user_id " +
                        "JOIN jobs j ON a.job_id = j.job_id " +
                        "JOIN companies c ON j.company_id = c.company_id " +
                        "WHERE c.user_id = ? AND a.status = 'SHORTLISTED' " +
                        "ORDER BY a.applied_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                tableModel.addRow(new Object[]{
                        rs.getInt("application_id"),
                        rs.getString("full_name"),
                        rs.getString("roll_number"),
                        rs.getString("job_title"),
                        rs.getString("status")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error loading applications: " + e.getMessage()
            );
        }
    }

    private void scheduleInterview() {

        int selectedRow = applicationTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a shortlisted student."
            );
            return;
        }

        try {

            int applicationId = Integer.parseInt(
                    tableModel.getValueAt(selectedRow, 0).toString()
            );

            Date interviewDate = Date.valueOf(
                    dateField.getText().trim()
            );

            Time interviewTime = Time.valueOf(
                    timeField.getText().trim()
            );

            String interviewMode =
                    modeBox.getSelectedItem().toString();

            String meetingLink = linkField.getText().trim();

            if ("Online".equals(interviewMode)
                    && meetingLink.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter the online meeting link."
                );
                return;
            }

            Interview interview = new Interview(
                    applicationId,
                    interviewDate,
                    interviewTime,
                    interviewMode,
                    meetingLink
            );

            InterviewDAO dao = new InterviewDAO();

            if (dao.scheduleInterview(interview)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Interview scheduled successfully!"
                );

                dateField.setText("");
                timeField.setText("");
                linkField.setText("");

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Unable to schedule interview."
                );
            }

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid date or time format.\n" +
                            "Date: YYYY-MM-DD\n" +
                            "Time: HH:MM:SS"
            );
        }
    }
}
