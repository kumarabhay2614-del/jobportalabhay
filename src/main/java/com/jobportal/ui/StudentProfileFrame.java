
package com.jobportal.ui;

import com.jobportal.dao.StudentDAO;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class StudentProfileFrame extends JFrame {

    private final int userId;

    private JLabel nameLabel;
    private JLabel emailLabel;
    private JLabel rollLabel;
    private JLabel branchLabel;
    private JLabel cgpaLabel;
    private JLabel yearLabel;
    private JLabel backlogsLabel;

    public StudentProfileFrame(int userId) {

        this.userId = userId;

        setTitle("Student Profile");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new GridLayout(8, 1, 10, 10));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 40, 25, 40)
        );
        mainPanel.setBackground(Color.WHITE);

        JLabel heading = new JLabel(
                "STUDENT PROFILE",
                SwingConstants.CENTER
        );
        heading.setFont(new Font("Arial", Font.BOLD, 25));

        nameLabel = createLabel("Name: Loading...");
        emailLabel = createLabel("Email: Loading...");
        rollLabel = createLabel("Roll Number:");
        branchLabel = createLabel("Branch:");
        cgpaLabel = createLabel("CGPA:");
        yearLabel = createLabel("Graduation Year:");
        backlogsLabel = createLabel("Backlogs:");

        mainPanel.add(heading);
        mainPanel.add(nameLabel);
        mainPanel.add(emailLabel);
        mainPanel.add(rollLabel);
        mainPanel.add(branchLabel);
        mainPanel.add(cgpaLabel);
        mainPanel.add(yearLabel);
        mainPanel.add(backlogsLabel);

        add(mainPanel);

        loadProfile();

        setVisible(true);
    }

    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.PLAIN, 16));

        return label;
    }

    private void loadProfile() {

        StudentDAO dao = new StudentDAO();

        Map<String, Object> profile =
                dao.getStudentProfile(userId);

        if (profile == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Student profile not found."
            );

            return;
        }

        nameLabel.setText("Name: " + profile.get("full_name"));
        emailLabel.setText("Email: " + profile.get("email"));
        rollLabel.setText("Roll Number: " + profile.get("roll_number"));
        branchLabel.setText("Branch: " + profile.get("branch"));
        cgpaLabel.setText("CGPA: " + profile.get("cgpa"));
        yearLabel.setText("Graduation Year: " +
                profile.get("graduation_year"));
        backlogsLabel.setText("Backlogs: " + profile.get("backlogs"));
    }
}
