package com.oes.ui.auth;

import com.oes.db.DatabaseConnection;
import com.oes.utils.StyleUtils;

import com.mongodb.client.MongoCollection;
import org.bson.Document;

import javax.swing.*;
import java.awt.*;

public class RegisterScreen extends JFrame {
    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;

    public RegisterScreen() {
        setTitle("OES - Student Registration");
        setSize(400, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(StyleUtils.SURFACE);

        initComponents();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        mainPanel.setBackground(StyleUtils.SURFACE);

        JLabel titleLabel = new JLabel("Register");
        titleLabel.setFont(StyleUtils.DISPLAY_FONT);
        titleLabel.setForeground(StyleUtils.ON_SURFACE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        StyleUtils.applyCardStyle(cardPanel);

        JLabel nameLabel = new JLabel("Full Name");
        nameField = new JTextField(20);
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel emailLabel = new JLabel("Email");
        emailField = new JTextField(20);
        emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel passwordLabel = new JLabel("Password");
        passwordField = new JPasswordField(20);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JButton registerBtn = new JButton("Register");
        StyleUtils.applyPrimaryButtonStyle(registerBtn);
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        registerBtn.addActionListener(e -> registerNewStudent());

        JButton backBtn = new JButton("Back to Login");
        StyleUtils.applySecondaryButtonStyle(backBtn);
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        backBtn.addActionListener(e -> {
            new LoginScreen().setVisible(true);
            this.dispose();
        });

        cardPanel.add(nameLabel);
        cardPanel.add(nameField);
        cardPanel.add(Box.createVerticalStrut(10));
        cardPanel.add(emailLabel);
        cardPanel.add(emailField);
        cardPanel.add(Box.createVerticalStrut(10));
        cardPanel.add(passwordLabel);
        cardPanel.add(passwordField);
        cardPanel.add(Box.createVerticalStrut(20));
        cardPanel.add(registerBtn);
        cardPanel.add(Box.createVerticalStrut(10));
        cardPanel.add(backBtn);

        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(cardPanel);

        add(mainPanel);
    }

    private void registerNewStudent() {
        String name = nameField.getText();
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.");
            return;
        }

        MongoCollection<Document> usersColl = DatabaseConnection.getInstance().getDatabase().getCollection("Users");
        Document exist = usersColl.find(new Document("email", email)).first();
        if (exist != null) {
            JOptionPane.showMessageDialog(this, "Email is already registered.");
            return;
        }

        Document newStudent = new Document("id", java.util.UUID.randomUUID().toString())
                .append("name", name)
                .append("email", email)
                .append("password", password)
                .append("role", "Student")
                .append("failed_attempts", 0)
                .append("is_logged_in", false);

        usersColl.insertOne(newStudent);
        JOptionPane.showMessageDialog(this, "Registration Successful! You can now login.");
        new LoginScreen().setVisible(true);
        this.dispose();
    }
}
