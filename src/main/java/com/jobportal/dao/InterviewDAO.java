
package com.jobportal.dao;

import com.jobportal.config.DBConnection;
import com.jobportal.model.Interview;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class InterviewDAO {

    // Schedule Interview
    public boolean scheduleInterview(Interview interview) {

        String sql = "INSERT INTO interviews "
                + "(application_id, interview_date, interview_time, "
                + "interview_mode, meeting_link, interview_status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, interview.getApplicationId());
            ps.setDate(2, interview.getInterviewDate());
            ps.setTime(3, interview.getInterviewTime());
            ps.setString(4, interview.getInterviewMode());
            ps.setString(5, interview.getMeetingLink());
            ps.setString(6, interview.getInterviewStatus());

            int result = ps.executeUpdate();

            return result > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Update Interview Result
    public boolean updateInterviewResult(int interviewId, String result) {

        String sql = "UPDATE interviews SET result = ? "
                + "WHERE interview_id = ?";

        if (!result.equals("SELECTED")
                && !result.equals("REJECTED")
                && !result.equals("PENDING")) {
            return false;
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, result);
            ps.setInt(2, interviewId);

            int rowsUpdated = ps.executeUpdate();

            return rowsUpdated > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
