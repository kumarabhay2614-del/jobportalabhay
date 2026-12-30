
package com.jobportal.ui;

import com.jobportal.config.DBConnection;
import com.jobportal.dao.PlacementDAO;
import com.jobportal.model.Placement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Date;

public class ManagePlacementsFrame extends JFrame {

    private final int userId;

    private JTable table;
    private DefaultTableModel model;

    private JTextField salaryField;
    private JTextField joiningDateField;

    public ManagePlacementsFrame(int userId) {

        this.userId = userId;

        setTitle("Manage Student Placements");
        setSize(1000, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JLabel heading = new JLabel(
                "MANAGE STUDENT PLACEMENTS",
                JLabel.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setForeground(new Color(25, 55, 95));
        heading.setBorder(
                BorderFactory.createEmptyBorder(15, 5, 15, 5)
        );

        add(heading, BorderLayout.NORTH);

        // Table
        model = new DefaultTableModel(
                new String[]{
                        "Application ID",
                        "Student Name",
                        "Roll Number",
                        "Job Title",
                        "Interview Result"
                }, 0
        );

        table = new JTable(model);
        table.setRowHeight(25);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // Bottom panel
        JPanel bottomPanel = new JPanel(
                new GridLayout(2, 1, 5, 5)
        );

        JPanel formPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 10)
        );

        formPanel.add(new JLabel("Offered Salary:"));

        salaryField = new JTextField(10);
        formPanel.add(salaryField);

        formPanel.add(new JLabel("Joining Date (YYYY-MM-DD):"));

        joiningDateField = new JTextField(12);
        formPanel.add(joiningDateField);

        JPanel buttonPanel = new JPanel();

        JButton placeButton = new JButton("Mark as Placed");
        JButton refreshButton = new JButton("Refresh");

        buttonPanel.add(placeButton);
        buttonPanel.add(refreshButton);

        bottomPanel.add(formPanel);
        bottomPanel.add(buttonPanel);

        add(bottomPanel, BorderLayout.SOUTH);

        placeButton.addActionListener(e -> markAsPlaced());
        refreshButton.addActionListener(e -> loadSelectedStudents());

        loadSelectedStudents();

        setVisible(true);
    }

    // Load selected students who are not already placed
    private void loadSelectedStudents() {

        model.setRowCount(0);

        String sql =
                "SELECT a.application_id, u.full_name, " +
                        "s.roll_number, j.job_title, i.result " +
                        "FROM applications a " +
                        "JOIN students s ON a.student_id = s.student_id " +
                        "JOIN users u ON s.user_id = u.user_id " +
                        "JOIN jobs j ON a.job_id = j.job_id " +
                        "JOIN companies c ON j.company_id = c.company_id " +
                        "JOIN interviews i ON a.application_id = i.application_id " +
                        "WHERE c.user_id = ? " +
                        "AND i.result = 'SELECTED' " +
                        "AND NOT EXISTS ( " +
                        "SELECT 1 FROM placements p " +
                        "WHERE p.application_id = a.application_id " +
                        ") " +
                        "ORDER BY a.applied_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                model.addRow(new Object[]{
                        rs.getInt("application_id"),
                        rs.getString("full_name"),
                        rs.getString("roll_number"),
                        rs.getString("job_title"),
                        rs.getString("result")
                });
            }

        } catch (Exception e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Error loading students: " + e.getMessage()
            );
        }
    }

    // Save placement
    private void markAsPlaced() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a student first!"
            );

            return;
        }

        try {

            int applicationId = Integer.parseInt(
                    model.getValueAt(selectedRow, 0).toString()
            );

            double salary = Double.parseDouble(
                    salaryField.getText().trim()
            );

            if (!Double.isFinite(salary) || salary <= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please enter a valid salary greater than zero."
                );
                return;
            }

            Date joiningDate = Date.valueOf(
                    joiningDateField.getText().trim()
            );

            Placement placement = new Placement(
                    applicationId,
                    salary,
                    joiningDate,
                    "SELECTED"
            );

            boolean saved = new PlacementDAO().addPlacement(placement);

            if (saved) {

                JOptionPane.showMessageDialog(
                        this,
                        "Student placement saved successfully!"
                );

                salaryField.setText("");
                joiningDateField.setText("");

                loadSelectedStudents();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Unable to save placement. Please check the database."
                );
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid salary."
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid joining date. Use YYYY-MM-DD."
            );

        } catch (Exception e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Error: " + e.getMessage()
            );
        }
    }
}
