
package com.jobportal.dao;

import com.jobportal.config.DBConnection;
import com.jobportal.model.Placement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PlacementDAO {

    // Add Placement
    public boolean addPlacement(Placement placement) {

        String sql = "INSERT INTO placements "
                + "(application_id, offered_salary, joining_date, placement_status) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, placement.getApplicationId());
            ps.setDouble(2, placement.getOfferedSalary());
            ps.setDate(3, placement.getJoiningDate());
            ps.setString(4, placement.getPlacementStatus());

            int result = ps.executeUpdate();

            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
