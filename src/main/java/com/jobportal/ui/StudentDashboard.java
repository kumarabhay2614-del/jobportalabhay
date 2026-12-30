
package com.jobportal.ui;

import javax.swing.*;
import java.awt.*;

public class StudentDashboard extends JFrame {

    private final int userId;

    public StudentDashboard(int userId) {

        this.userId = userId;

        setTitle("Job Portal - Student Dashboard");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Header
        JLabel heading = new JLabel(
                "STUDENT DASHBOARD",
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

        // Buttons
        JButton profileButton =
                new JButton("My Profile");

        JButton jobsButton =
                new JButton("View Jobs");

        JButton applicationsButton =
                new JButton("My Applications");

        JButton interviewButton =
                new JButton("My Interviews");

        JButton placementButton =
                new JButton("Placement Details");

        JButton logoutButton =
                new JButton("Logout");

        // Button styling
        JButton[] buttons = {
                profileButton,
                jobsButton,
                applicationsButton,
                interviewButton,
                placementButton,
                logoutButton
        };

        for (JButton button : buttons) {

            button.setFont(
                    new Font("Arial", Font.BOLD, 16)
            );

            button.setBackground(
                    new Color(230, 240, 250)
            );

            button.setForeground(
                    new Color(25, 55, 95)
            );

            button.setFocusPainted(false);
        }

        // Dashboard panel
        JPanel panel = new JPanel(
                new GridLayout(3, 2, 20, 20)
        );

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        40, 50, 40, 50
                )
        );

        panel.add(profileButton);
        panel.add(jobsButton);
        panel.add(applicationsButton);
        panel.add(interviewButton);
        panel.add(placementButton);
        panel.add(logoutButton);

        add(panel, BorderLayout.CENTER);

        // Button actions

        profileButton.addActionListener(e ->
                new StudentProfileFrame(userId)
        );

        jobsButton.addActionListener(e ->
                new ViewJobsFrame(userId)
        );

        applicationsButton.addActionListener(e ->
                new MyApplicationsFrame(userId)
        );

        interviewButton.addActionListener(e ->
                new StudentInterviewFrame(userId)
        );

        // Placement Details - Actual Window
        placementButton.addActionListener(e ->
                new StudentPlacementFrame(userId)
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
