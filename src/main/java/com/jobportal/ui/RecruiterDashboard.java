
package com.jobportal.ui;

import javax.swing.*;
import java.awt.*;

public class RecruiterDashboard extends JFrame {

    private final int userId;

    public RecruiterDashboard(int userId) {

        this.userId = userId;

        setTitle("Job Portal - Recruiter Dashboard");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Header
        JLabel heading = new JLabel(
                "RECRUITER DASHBOARD",
                JLabel.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setForeground(Color.WHITE);
        heading.setOpaque(true);
        heading.setBackground(new Color(25, 55, 95));

        heading.setBorder(
                BorderFactory.createEmptyBorder(25, 10, 25, 10)
        );

        add(heading, BorderLayout.NORTH);

        // Dashboard Buttons
        JButton companyProfileButton =
                new JButton("Company Profile");

        JButton addJobButton =
                new JButton("Add New Job");

        JButton manageJobsButton =
                new JButton("Manage Jobs");

        JButton viewApplicationsButton =
                new JButton("View Applications");

        JButton scheduleInterviewButton =
                new JButton("Schedule Interview");

        JButton manageResultsButton =
                new JButton("Manage Interview Results");

        JButton managePlacementsButton =
                new JButton("Manage Placements");

        JButton logoutButton =
                new JButton("Logout");

        // Button Styling
        JButton[] buttons = {
                companyProfileButton,
                addJobButton,
                manageJobsButton,
                viewApplicationsButton,
                scheduleInterviewButton,
                manageResultsButton,
                managePlacementsButton,
                logoutButton
        };

        for (JButton button : buttons) {

            button.setFont(
                    new Font("Arial", Font.BOLD, 15)
            );

            button.setBackground(
                    new Color(230, 240, 250)
            );

            button.setForeground(
                    new Color(25, 55, 95)
            );

            button.setFocusPainted(false);
        }

        // Main Panel
        JPanel panel = new JPanel(
                new GridLayout(4, 2, 20, 20)
        );

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        35, 50, 35, 50
                )
        );

        panel.add(companyProfileButton);
        panel.add(addJobButton);
        panel.add(manageJobsButton);
        panel.add(viewApplicationsButton);
        panel.add(scheduleInterviewButton);
        panel.add(manageResultsButton);
        panel.add(managePlacementsButton);
        panel.add(logoutButton);

        add(panel, BorderLayout.CENTER);

        // Button Actions

        companyProfileButton.addActionListener(e ->
                new CompanyProfileFrame(userId)
        );

        addJobButton.addActionListener(e ->
                new AddJobFrame(userId)
        );

        // Manage Jobs - Connected
        manageJobsButton.addActionListener(e ->
                new ManageJobsFrame(userId)
        );

        viewApplicationsButton.addActionListener(e ->
                new ViewApplicationsFrame(userId)
        );

        scheduleInterviewButton.addActionListener(e ->
                new ScheduleInterviewFrame(userId)
        );

        manageResultsButton.addActionListener(e ->
                new ManageInterviewResultsFrame(userId)
        );

        managePlacementsButton.addActionListener(e ->
                new ManagePlacementsFrame(userId)
        );

        logoutButton.addActionListener(e -> {

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to logout?",
                    "Logout",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {

                dispose();

                new LoginFrame();
            }
        });

        setVisible(true);
    }
}
