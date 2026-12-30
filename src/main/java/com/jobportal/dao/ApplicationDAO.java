
package com.jobportal.dao;

import com.jobportal.config.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ApplicationDAO {

    public String applyForJob(int userId, int jobId) {

        String studentSql =
                "SELECT student_id FROM students WHERE user_id = ?";

        String checkSql =
                "SELECT application_id FROM applications " +
                        "WHERE student_id = ? AND job_id = ?";

        String insertSql =
                "INSERT INTO applications (student_id, job_id) " +
                        "VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            int studentId;

            // Find student ID using logged-in user ID
            try (PreparedStatement ps = con.prepareStatement(studentSql)) {

                ps.setInt(1, userId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        return "Student profile not found!";
                    }

                    studentId = rs.getInt("student_id");
                }
            }

            // Check duplicate application
            try (PreparedStatement ps = con.prepareStatement(checkSql)) {

                ps.setInt(1, studentId);
                ps.setInt(2, jobId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        return "You have already applied for this job!";
                    }
                }
            }

            // Save application
            try (PreparedStatement ps = con.prepareStatement(insertSql)) {

                ps.setInt(1, studentId);
                ps.setInt(2, jobId);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    return "Application Submitted Successfully!";
                }
            }

        } catch (Exception e) {
            System.out.println("Application Error: " + e.getMessage());
            return "Application failed: " + e.getMessage();
        }

        return "Application failed!";
    }
}
