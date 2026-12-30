
package com.jobportal.dao;

import com.jobportal.config.DBConnection;
import com.jobportal.model.Job;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class JobDAO {

    public List<Job> getAvailableJobs() {

        List<Job> jobs = new ArrayList<>();

        String sql = "SELECT * FROM jobs WHERE status = 'APPROVED'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Job job = new Job();

                job.setJobId(rs.getInt("job_id"));
                job.setCompanyId(rs.getInt("company_id"));
                job.setJobTitle(rs.getString("job_title"));
                job.setDescription(rs.getString("description"));
                job.setMinimumCgpa(rs.getDouble("minimum_cgpa"));
                job.setAllowedBranch(rs.getString("allowed_branch"));
                job.setSalaryPackage(rs.getDouble("salary_package"));
                job.setJobLocation(rs.getString("job_location"));
                job.setStatus(rs.getString("status"));

                jobs.add(job);
            }

        } catch (Exception e) {
            System.out.println("Job Fetch Error: " + e.getMessage());
        }

        return jobs;
    }
}
