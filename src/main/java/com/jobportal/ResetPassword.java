
package com.jobportal.main;

import com.jobportal.config.DBConnection;
import com.jobportal.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class ResetPassword {

    public static void main(String[] args) {

        // Apna naya password yahan set karo
        String newPassword = "Abhay123";

        String hashedPassword =
                PasswordUtil.hashPassword(newPassword);

        String sql = "UPDATE users SET password = ? WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, hashedPassword);
            ps.setInt(2, 1);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Password Reset Successful!");
            } else {
                System.out.println("User ID not found!");
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}

