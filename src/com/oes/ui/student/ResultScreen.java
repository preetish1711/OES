package com.oes.ui.student;

import com.oes.models.User;
import com.oes.utils.StyleUtils;

import javax.swing.*;
import java.awt.*;

public class ResultScreen extends JFrame {

    public ResultScreen(User student, int score, int total, JFrame dashboard, boolean violation, int correctCount, int incorrectCount) {
        setTitle("OES - Examination Result");
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(StyleUtils.SURFACE);

        initComponents(score, total, dashboard, violation, correctCount, incorrectCount);
    }

    private void initComponents(int score, int total, JFrame dashboard, boolean violation, int correctCount, int incorrectCount) {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        mainPanel.setBackground(StyleUtils.SURFACE);

        JLabel titleLabel = new JLabel("Exam Completed");
        titleLabel.setFont(StyleUtils.DISPLAY_FONT);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        StyleUtils.applyCardStyle(cardPanel);
        
        int maxMarks = total * 4;
        JLabel scoreLabel = new JLabel(score + " / " + maxMarks);
        scoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        scoreLabel.setForeground(StyleUtils.PRIMARY_COLOR);
        scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        double percentage = maxMarks > 0 ? ((double) score / maxMarks) * 100 : 0;
        JLabel passLabel = new JLabel();
        passLabel.setFont(StyleUtils.TITLE_FONT);
        
        if (violation) {
            passLabel.setText("FAILED - CHEATING DETECTED");
            passLabel.setForeground(StyleUtils.WARNING_COLOR);
        } else {
            passLabel.setText(percentage >= 50 ? "PASSED" : "FAILED");
            passLabel.setForeground(percentage >= 50 ? StyleUtils.SUCCESS_COLOR : StyleUtils.WARNING_COLOR);
        }
        
        passLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Score Breakdown Panel
        JPanel breakdownPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        breakdownPanel.setBackground(StyleUtils.SURFACE_CONTAINER_LOWEST);
        breakdownPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel correctInfo = new JLabel("\u2713 " + correctCount + " Correct (+" + (correctCount * 4) + ")");
        correctInfo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        correctInfo.setForeground(StyleUtils.SUCCESS_COLOR);

        JLabel incorrectInfo = new JLabel("\u2717 " + incorrectCount + " Incorrect (\u2212" + incorrectCount + ")");
        incorrectInfo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        incorrectInfo.setForeground(StyleUtils.WARNING_COLOR);

        breakdownPanel.add(correctInfo);
        breakdownPanel.add(incorrectInfo);

        // Marking scheme note
        JLabel markingNote = new JLabel("Marking: Correct +4 | Incorrect \u22121");
        markingNote.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        markingNote.setForeground(new Color(150, 150, 150));
        markingNote.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton returnBtn = new JButton("Return to Dashboard");
        StyleUtils.applyPrimaryButtonStyle(returnBtn);
        returnBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        returnBtn.addActionListener(e -> {
            dashboard.setVisible(true);
            this.dispose();
        });

        cardPanel.add(Box.createVerticalStrut(20));
        cardPanel.add(scoreLabel);
        cardPanel.add(Box.createVerticalStrut(10));
        cardPanel.add(passLabel);
        cardPanel.add(Box.createVerticalStrut(15));
        cardPanel.add(breakdownPanel);
        cardPanel.add(Box.createVerticalStrut(8));
        cardPanel.add(markingNote);
        cardPanel.add(Box.createVerticalStrut(20));
        
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(30));
        mainPanel.add(cardPanel);
        mainPanel.add(Box.createVerticalStrut(30));
        mainPanel.add(returnBtn);

        add(mainPanel);
    }
}
