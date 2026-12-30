
package com.jobportal.dao;

import com.jobportal.config.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class StudentDAO {

    // Get Student Profile
    public Map<String, Object> getStudentProfile(int userId) {

        String sql = "SELECT u.user_id, u.full_name, u.email, " +
                "s.student_id, s.roll_number, s.branch, " +
                "s.cgpa, s.graduation_year, s.backlogs " +
                "FROM users u " +
                "LEFT JOIN students s ON u.user_id = s.user_id " +
                "WHERE u.user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Map<String, Object> profile = new HashMap<>();

                    profile.put("user_id", rs.getInt("user_id"));
                    profile.put("full_name", rs.getString("full_name"));
                    profile.put("email", rs.getString("email"));
                    profile.put("roll_number", rs.getString("roll_number"));
                    profile.put("branch", rs.getString("branch"));
                    profile.put("cgpa", rs.getObject("cgpa"));
                    profile.put("graduation_year",
                            rs.getObject("graduation_year"));
                    profile.put("backlogs", rs.getObject("backlogs"));

                    return profile;
                }
            }

        } catch (SQLException e) {
            System.out.println("Profile Error: " + e.getMessage());
        }

        return null;
    }

    // Update Student Profile
    public boolean updateStudentProfile(
            int userId,
            String rollNumber,
            String branch,
            double cgpa,
            int graduationYear,
            int backlogs) {

        String sql = "UPDATE students SET roll_number=?, branch=?, " +
                "cgpa=?, graduation_year=?, backlogs=? WHERE user_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, rollNumber);
            ps.setString(2, branch);
            ps.setDouble(3, cgpa);
            ps.setInt(4, graduationYear);
            ps.setInt(5, backlogs);
            ps.setInt(6, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Update Error: " + e.getMessage());
            return false;
        }
    }
}
