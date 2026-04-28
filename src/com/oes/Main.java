package com.oes;

import com.formdev.flatlaf.FlatDarkLaf;
import com.oes.db.DatabaseConnection;
import com.oes.ui.auth.LoginScreen;

import com.mongodb.client.MongoCollection;
import org.bson.Document;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        // Apply FlatLaf look and feel
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception ex) {
            System.err.println("Failed to initialize LaF");
        }

        SwingUtilities.invokeLater(() -> {
            // Initialize database map and seed Admin
            seedAdminUser();

            // Open Auth window
            LoginScreen loginScreen = new LoginScreen();
            loginScreen.setVisible(true);
        });
    }

    private static void seedAdminUser() {
        MongoCollection<Document> users = DatabaseConnection.getInstance().getDatabase().getCollection("Users");

        if (users.countDocuments(new Document("email", "admin@oes.com")) == 0) {
            Document admin = new Document("id", java.util.UUID.randomUUID().toString())
                    .append("name", "Super Admin")
                    .append("email", "admin@oes.com")
                    .append("password", "admin123")
                    .append("role", "Admin")
                    .append("failed_attempts", 0)
                    .append("is_logged_in", false);
            users.insertOne(admin);
            System.out.println("Seeded default Admin user (admin@oes.com / admin123)");
        }
    }
}
