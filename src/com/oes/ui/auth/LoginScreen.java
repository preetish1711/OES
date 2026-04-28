package com.oes.ui.auth;

import com.oes.db.DatabaseConnection;
import com.oes.models.User;
import com.oes.ui.admin.AdminDashboard;
import com.oes.ui.student.StudentDashboard;
import com.oes.utils.StyleUtils;

import com.mongodb.client.MongoCollection;
import org.bson.Document;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.prefs.Preferences;

public class LoginScreen extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;
    private JCheckBox rememberMeBox;
    private Preferences prefs;

    public LoginScreen() {
        setTitle("OES - Login");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(StyleUtils.SURFACE);
        
        prefs = Preferences.userNodeForPackage(LoginScreen.class);

        initComponents();
        loadPreferences();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        mainPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Welcome Back");
        titleLabel.setFont(StyleUtils.DISPLAY_FONT);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subTitleLabel = new JLabel("Please enter your details to login");
        subTitleLabel.setFont(StyleUtils.BODY_FONT);
        subTitleLabel.setForeground(StyleUtils.ON_SURFACE_VARIANT);
        subTitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        StyleUtils.applyCardStyle(cardPanel);

        // Email
        JLabel emailLabel = new JLabel("Email");
        emailLabel.setFont(StyleUtils.BODY_FONT);
        emailLabel.setForeground(StyleUtils.ON_SURFACE);
        emailLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        emailField = new JTextField(20);
        emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        emailField.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Password
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(StyleUtils.BODY_FONT);
        passwordLabel.setForeground(StyleUtils.ON_SURFACE);
        passwordLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        passwordField = new JPasswordField(20);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        rememberMeBox = new JCheckBox("Remember Me");
        rememberMeBox.setFont(StyleUtils.BODY_FONT);
        rememberMeBox.setForeground(StyleUtils.ON_SURFACE);
        rememberMeBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        rememberMeBox.setBackground(StyleUtils.SURFACE_CONTAINER_LOWEST);

        JButton loginButton = new JButton("Login");
        StyleUtils.applyPrimaryButtonStyle(loginButton);
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        loginButton.addActionListener(this::handleLogin);

        JButton registerButton = new JButton("Create Student Account");
        StyleUtils.applySecondaryButtonStyle(registerButton);
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        registerButton.addActionListener(e -> {
            new RegisterScreen().setVisible(true);
            this.dispose();
        });

        cardPanel.add(emailLabel);
        cardPanel.add(Box.createVerticalStrut(5));
        cardPanel.add(emailField);
        cardPanel.add(Box.createVerticalStrut(15));
        cardPanel.add(passwordLabel);
        cardPanel.add(Box.createVerticalStrut(5));
        cardPanel.add(passwordField);
        cardPanel.add(Box.createVerticalStrut(10));
        cardPanel.add(rememberMeBox);
        cardPanel.add(Box.createVerticalStrut(25));
        cardPanel.add(loginButton);
        cardPanel.add(Box.createVerticalStrut(10));
        cardPanel.add(registerButton);

        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(subTitleLabel);
        mainPanel.add(Box.createVerticalStrut(30));
        mainPanel.add(cardPanel);

        // Add a wrapper with GridBagLayout to perfectly center horizontally AND vertically
        JPanel wrapperPanel = new JPanel(new GridBagLayout()) {
            private Image backgroundImage;
            {
                try {
                    java.io.File imgFile = new java.io.File("src/com/oes/assets/login_bg.png");
                    if (imgFile.exists()) {
                        backgroundImage = new ImageIcon(imgFile.getAbsolutePath()).getImage();
                    } else {
                        java.net.URL imgUrl = getClass().getResource("/com/oes/assets/login_bg.png");
                        if (imgUrl != null) {
                            backgroundImage = new ImageIcon(imgUrl).getImage();
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Could not load background image.");
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    
                    // High quality rendering
                    g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    
                    int pw = getWidth();
                    int ph = getHeight();
                    int iw = backgroundImage.getWidth(null);
                    int ih = backgroundImage.getHeight(null);
                    
                    if (iw > 0 && ih > 0) {
                        double panelAspect = (double) pw / ph;
                        double imgAspect = (double) iw / ih;
                        
                        int drawW = pw;
                        int drawH = ph;
                        int drawX = 0;
                        int drawY = 0;
                        
                        // Zoom to Fill scale algorithm
                        if (panelAspect > imgAspect) {
                            drawW = pw;
                            drawH = (int) (pw / imgAspect);
                            drawY = (ph - drawH) / 2;
                        } else {
                            drawH = ph;
                            drawW = (int) (ph * imgAspect);
                            drawX = (pw - drawW) / 2;
                        }
                        
                        g2d.drawImage(backgroundImage, drawX, drawY, drawW, drawH, this);
                    }
                    
                    // Subtle dark overlay to ensure text visibility
                    g2d.setColor(new Color(18, 18, 18, 170));
                    g2d.fillRect(0, 0, pw, ph);
                    
                    g2d.dispose();
                }
            }
        };
        wrapperPanel.add(mainPanel);

        add(wrapperPanel);
    }

    private void handleLogin(ActionEvent e) {
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());

        MongoCollection<Document> usersColl = DatabaseConnection.getInstance().getDatabase().getCollection("Users");
        Document userDoc = usersColl.find(new Document("email", email)).first();

        if (userDoc != null) {
            Integer failedAttempts = userDoc.getInteger("failed_attempts");
            if (failedAttempts == null) failedAttempts = 0;
            
            if (failedAttempts >= 3) {
                JOptionPane.showMessageDialog(this, "Account locked due to too many failed attempts. Contact Admin.", "Locked Out", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Boolean isLoggedIn = userDoc.getBoolean("is_logged_in");
            if (isLoggedIn != null && isLoggedIn) {
                int choice = JOptionPane.showConfirmDialog(this, 
                        "Account is currently logged in elsewhere.\nDo you want to terminate the previous session and continue joining?", 
                        "Active Session Detected", 
                        JOptionPane.YES_NO_OPTION, 
                        JOptionPane.WARNING_MESSAGE);
                if (choice != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            if (password.equals(userDoc.getString("password"))) {
                // Success: Reset failures, mark logged in
                usersColl.updateOne(new Document("id", userDoc.getString("id")),
                        new Document("$set", new Document("failed_attempts", 0).append("is_logged_in", true)));

                User user = new User(
                    userDoc.getString("id"),
                    userDoc.getString("name"),
                    userDoc.getString("email"),
                    userDoc.getString("password"),
                    userDoc.getString("role")
                );

                if (rememberMeBox.isSelected()) {
                    prefs.put("oes_email", email);
                    prefs.put("oes_password", password);
                } else {
                    prefs.remove("oes_email");
                    prefs.remove("oes_password");
                }

                if ("Admin".equalsIgnoreCase(user.getRole()) || "Teacher".equalsIgnoreCase(user.getRole())) {
                    new AdminDashboard(user).setVisible(true);
                } else {
                    new StudentDashboard(user).setVisible(true);
                }
                this.dispose();
            } else {
                // Failure: Increment counter
                failedAttempts++;
                usersColl.updateOne(new Document("id", userDoc.getString("id")),
                        new Document("$set", new Document("failed_attempts", failedAttempts)));
                JOptionPane.showMessageDialog(this, "Invalid credentials! Attempts remaining: " + (3 - failedAttempts), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Invalid credentials!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadPreferences() {
        String savedEmail = prefs.get("oes_email", "");
        String savedPassword = prefs.get("oes_password", "");
        if (!savedEmail.isEmpty()) {
            emailField.setText(savedEmail);
            passwordField.setText(savedPassword);
            rememberMeBox.setSelected(true);
        }
    }
}
