
package com.jobportal.dao;

import com.jobportal.config.DBConnection;
import com.jobportal.model.User;
import com.jobportal.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    // REGISTER USER
    public boolean registerUser(User user) {

        String sql = "INSERT INTO users " +
                "(full_name, email, password, role) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3,
                    PasswordUtil.hashPassword(user.getPassword()));
            ps.setString(4, user.getRole());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        user.setUserId(rs.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            System.out.println("Registration Error: " + e.getMessage());
        }

        return false;
    }

    // LOGIN USER
    public User loginUser(String email, String password) {

        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String hashedPassword =
                            rs.getString("password");

                    if (PasswordUtil.checkPassword(
                            password, hashedPassword)) {

                        User user = new User(
                                rs.getString("full_name"),
                                rs.getString("email"),
                                "",
                                rs.getString("role")
                        );

                        user.setUserId(rs.getInt("user_id"));

                        return user;
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Login Error: " + e.getMessage());
        }

        return null;
    }
}
