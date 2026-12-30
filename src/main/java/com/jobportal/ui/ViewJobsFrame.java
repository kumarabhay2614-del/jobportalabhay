
package com.jobportal.ui;

import com.jobportal.dao.JobDAO;
import com.jobportal.dao.ApplicationDAO;
import com.jobportal.model.Job;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ViewJobsFrame extends JFrame {

    private JTable jobTable;
    private DefaultTableModel tableModel;
    private final int userId;

    public ViewJobsFrame(int userId) {

        this.userId = userId;

        setTitle("Job Portal - Available Jobs");
        setSize(1000, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        String[] columns = {
                "Job ID",
                "Job Title",
                "Description",
                "Minimum CGPA",
                "Branch",
                "Salary",
                "Location",
                "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        jobTable = new JTable(tableModel);
        jobTable.setRowHeight(25);
        jobTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JButton refreshButton = new JButton("Refresh");
        JButton applyButton = new JButton("Apply for Selected Job");

        refreshButton.addActionListener(e -> loadJobs());

        applyButton.addActionListener(e ->
                applyForSelectedJob()
        );

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(refreshButton);
        buttonPanel.add(applyButton);

        add(buttonPanel, BorderLayout.NORTH);
        add(new JScrollPane(jobTable), BorderLayout.CENTER);

        loadJobs();

        setVisible(true);
    }

    private void loadJobs() {

        tableModel.setRowCount(0);

        JobDAO jobDAO = new JobDAO();
        List<Job> jobs = jobDAO.getAvailableJobs();

        for (Job job : jobs) {

            Object[] row = {
                    job.getJobId(),
                    job.getJobTitle(),
                    job.getDescription(),
                    job.getMinimumCgpa(),
                    job.getAllowedBranch(),
                    job.getSalaryPackage(),
                    job.getJobLocation(),
                    job.getStatus()
            };

            tableModel.addRow(row);
        }

        if (jobs.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No approved jobs available currently."
            );
        }
    }

    private void applyForSelectedJob() {

        int selectedRow = jobTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a job first!"
            );
            return;
        }

        int jobId = Integer.parseInt(
                tableModel.getValueAt(selectedRow, 0).toString()
        );

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to apply for this job?",
                "Confirm Application",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            ApplicationDAO dao = new ApplicationDAO();

            String result = dao.applyForJob(userId, jobId);

            JOptionPane.showMessageDialog(this, result);
        }
    }
}
