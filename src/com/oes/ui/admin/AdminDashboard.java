package com.oes.ui.admin;

import com.oes.models.User;
import com.oes.ui.auth.LoginScreen;
import com.oes.utils.StyleUtils;
import com.oes.db.DatabaseConnection;
import com.mongodb.client.MongoCollection;
import org.bson.Document;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class AdminDashboard extends JFrame {
    private User adminUser;
    private JPanel contentPanel;
    private CardLayout cardLayout;

    public AdminDashboard(User adminUser) {
        this.adminUser = adminUser;
        setTitle("OES - Admin Dashboard");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(StyleUtils.SURFACE);
        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                clearSession();
            }
        });

        initComponents();
    }

    private void clearSession() {
        MongoCollection<Document> usersColl = DatabaseConnection.getInstance().getDatabase().getCollection("Users");
        usersColl.updateOne(new Document("id", adminUser.getId()), new Document("$set", new Document("is_logged_in", false)));
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(240, 600));
        StyleUtils.applySidebarStyle(sidebar);
        sidebar.setBorder(BorderFactory.createEmptyBorder(30, 20, 20, 20));

        JLabel welcomeLabel = new JLabel("Hello, " + adminUser.getName());
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JButton btnManageUsers = new JButton("Manage Users");
        StyleUtils.applySidebarButtonStyle(btnManageUsers);
        btnManageUsers.setMaximumSize(new Dimension(200, 45));
        btnManageUsers.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnManageQuestions = new JButton("Manage Questions");
        StyleUtils.applySidebarButtonStyle(btnManageQuestions);
        btnManageQuestions.setMaximumSize(new Dimension(200, 45));
        btnManageQuestions.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnStudentResults = new JButton("Student Results");
        StyleUtils.applySidebarButtonStyle(btnStudentResults);
        btnStudentResults.setMaximumSize(new Dimension(200, 45));
        btnStudentResults.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnLogout = new JButton("Logout");
        StyleUtils.applySidebarButtonStyle(btnLogout);
        btnLogout.setMaximumSize(new Dimension(200, 45));
        btnLogout.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(welcomeLabel);
        sidebar.add(Box.createVerticalStrut(40));
        sidebar.add(btnManageUsers);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnManageQuestions);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnStudentResults);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnLogout);

        // Content Area
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(StyleUtils.SURFACE);

        ManageUsersPanel manageUsersPanel = new ManageUsersPanel();
        ManageQuestionsPanel manageQuestionsPanel = new ManageQuestionsPanel();
        StudentResultsPanel studentResultsPanel = new StudentResultsPanel();

        contentPanel.add(manageUsersPanel, "users");
        contentPanel.add(manageQuestionsPanel, "questions");
        contentPanel.add(studentResultsPanel, "results");

        // Action Listeners
        btnManageUsers.addActionListener(e -> cardLayout.show(contentPanel, "users"));
        btnManageQuestions.addActionListener(e -> cardLayout.show(contentPanel, "questions"));
        btnStudentResults.addActionListener(e -> {
            studentResultsPanel.refreshData();
            cardLayout.show(contentPanel, "results");
        });
        btnLogout.addActionListener(e -> {
            clearSession();
            new LoginScreen().setVisible(true);
            this.dispose();
        });

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }
}
