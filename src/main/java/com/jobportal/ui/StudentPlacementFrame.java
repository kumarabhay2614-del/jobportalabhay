
package com.jobportal.ui;

import com.jobportal.config.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class StudentPlacementFrame extends JFrame {

    private final int userId;

    public StudentPlacementFrame(int userId) {

        this.userId = userId;

        setTitle("My Placement Details");
        setSize(850, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Header
        JLabel heading = new JLabel(
                "MY PLACEMENT DETAILS",
                JLabel.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(new Color(25, 55, 95));
        heading.setBorder(
                BorderFactory.createEmptyBorder(20, 10, 20, 10)
        );

        add(heading, BorderLayout.NORTH);

        // Table
        String[] columns = {
                "Company Name",
                "Job Title",
                "Offered Salary",
                "Joining Date",
                "Placement Status"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 14));

        add(new JScrollPane(table), BorderLayout.CENTER);

        // Load placement details
        loadPlacementDetails(model);

        setVisible(true);
    }

    private void loadPlacementDetails(DefaultTableModel model) {

        String sql =
                "SELECT c.company_name, j.job_title, " +
                        "p.offered_salary, p.joining_date, " +
                        "p.placement_status " +
                        "FROM placements p " +
                        "JOIN applications a " +
                        "ON p.application_id = a.application_id " +
                        "JOIN students s " +
                        "ON a.student_id = s.student_id " +
                        "JOIN jobs j " +
                        "ON a.job_id = j.job_id " +
                        "JOIN companies c " +
                        "ON j.company_id = c.company_id " +
                        "WHERE s.user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                model.addRow(new Object[]{
                        rs.getString("company_name"),
                        rs.getString("job_title"),
                        "₹" + rs.getBigDecimal("offered_salary"),
                        rs.getDate("joining_date"),
                        rs.getString("placement_status")
                });
            }

            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "No placement details available yet."
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Error loading placement details: "
                            + e.getMessage()
            );
        }
    }
}
