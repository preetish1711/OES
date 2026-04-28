package com.oes.ui.student;

import com.oes.db.DatabaseConnection;
import com.oes.models.User;
import com.oes.ui.auth.LoginScreen;
import com.oes.utils.StyleUtils;

import com.mongodb.client.MongoCollection;
import org.bson.Document;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class StudentDashboard extends JFrame {
    private User studentUser;

    public StudentDashboard(User studentUser) {
        this.studentUser = studentUser;
        setTitle("OES - Student Dashboard");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(StyleUtils.SURFACE);

        initComponents();

        // Handle window closure to free up concurrent login
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                clearSession();
            }
        });
    }

    private void clearSession() {
        MongoCollection<Document> usersColl = DatabaseConnection.getInstance().getDatabase().getCollection("Users");
        usersColl.updateOne(new Document("id", studentUser.getId()), new Document("$set", new Document("is_logged_in", false)));
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(StyleUtils.SURFACE);

        // Sidebar equivalent for consistency
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        StyleUtils.applySidebarStyle(header);
        header.setPreferredSize(new Dimension(240, 500));
        header.setBorder(BorderFactory.createEmptyBorder(30, 20, 20, 20));
        
        JLabel welcomeLabel = new JLabel("Hello, " + studentUser.getName());
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton logoutBtn = new JButton("Logout");
        StyleUtils.applySidebarButtonStyle(logoutBtn);
        logoutBtn.setMaximumSize(new Dimension(200, 45));
        logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutBtn.addActionListener(e -> {
            clearSession();
            new LoginScreen().setVisible(true);
            this.dispose();
        });
        
        header.add(welcomeLabel);
        header.add(Box.createVerticalGlue());
        header.add(logoutBtn);

        mainPanel.add(header, BorderLayout.WEST);

        // Content
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(StyleUtils.SURFACE);

        JPanel cardPanel = new JPanel();
        StyleUtils.applyCardStyle(cardPanel);
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setPreferredSize(new Dimension(400, 250));
        
        JLabel infoLabel = new JLabel("Available Exams");
        infoLabel.setFont(StyleUtils.DISPLAY_FONT);
        infoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        long questionCount = DatabaseConnection.getInstance().getDatabase().getCollection("Questions").countDocuments();
        
        JLabel countLabel = new JLabel("Total Questions: " + questionCount);
        countLabel.setFont(StyleUtils.BODY_FONT);
        countLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton startExamBtn = new JButton("Start Exam");
        StyleUtils.applyPrimaryButtonStyle(startExamBtn);
        startExamBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        startExamBtn.addActionListener(e -> startExam());

        cardPanel.add(infoLabel);
        cardPanel.add(Box.createVerticalStrut(10));
        cardPanel.add(countLabel);
        cardPanel.add(Box.createVerticalStrut(20));
        cardPanel.add(startExamBtn);

        contentPanel.add(cardPanel);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    private void startExam() {
        long questionCount = DatabaseConnection.getInstance().getDatabase().getCollection("Questions").countDocuments();
        if (questionCount == 0) {
            JOptionPane.showMessageDialog(this, "No questions available for the exam.");
            return;
        }

        ExamScreen examScreen = new ExamScreen(studentUser, this);
        examScreen.setVisible(true);
        this.setVisible(false);
    }
}
