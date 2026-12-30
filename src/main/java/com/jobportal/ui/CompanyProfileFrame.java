
package com.jobportal.ui;

import com.jobportal.config.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class CompanyProfileFrame extends JFrame {

    private final int userId;

    private JTextField companyNameField;
    private JTextField websiteField;
    private JTextField locationField;

    public CompanyProfileFrame(int userId) {

        this.userId = userId;

        setTitle("Company Profile");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 15));
        panel.setBorder(
                BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        companyNameField = new JTextField();
        websiteField = new JTextField();
        locationField = new JTextField();

        JButton saveButton = new JButton("Save Profile");
        JButton closeButton = new JButton("Close");

        panel.add(new JLabel("Company Name:"));
        panel.add(companyNameField);

        panel.add(new JLabel("Website:"));
        panel.add(websiteField);

        panel.add(new JLabel("Location:"));
        panel.add(locationField);

        panel.add(saveButton);
        panel.add(closeButton);

        add(panel);

        saveButton.addActionListener(e -> saveCompanyProfile());
        closeButton.addActionListener(e -> dispose());

        loadCompanyProfile();

        setVisible(true);
    }

    private void loadCompanyProfile() {

        String sql = "SELECT * FROM companies WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                companyNameField.setText(rs.getString("company_name"));
                websiteField.setText(rs.getString("website"));
                locationField.setText(rs.getString("location"));
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error loading profile: " + e.getMessage()
            );
        }
    }

    private void saveCompanyProfile() {

        String companyName = companyNameField.getText().trim();
        String website = websiteField.getText().trim();
        String location = locationField.getText().trim();

        if (companyName.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter company name."
            );
            return;
        }

        String sql = "INSERT INTO companies "
                + "(user_id, company_name, website, location) "
                + "VALUES (?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "company_name = VALUES(company_name), "
                + "website = VALUES(website), "
                + "location = VALUES(location)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, companyName);
            ps.setString(3, website);
            ps.setString(4, location);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Company Profile Saved Successfully!"
            );

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error saving profile: " + e.getMessage()
            );
        }
    }
}
