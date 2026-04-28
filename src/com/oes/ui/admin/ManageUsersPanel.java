package com.oes.ui.admin;

import com.oes.db.DatabaseConnection;
import com.oes.utils.StyleUtils;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import org.bson.Document;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.UUID;

public class ManageUsersPanel extends JPanel {
    private DefaultTableModel tableModel;
    private JTable usersTable;

    public ManageUsersPanel() {
        setLayout(new BorderLayout());
        setBackground(StyleUtils.SURFACE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initComponents();
        loadUsers();
    }

    private void initComponents() {
        JLabel title = new JLabel("Manage Users");
        title.setFont(StyleUtils.DISPLAY_FONT);
        add(title, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Email", "Role"}, 0);
        usersTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(usersTable);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(StyleUtils.SURFACE);

        JButton btnAdd = new JButton("Add User");
        StyleUtils.applyPrimaryButtonStyle(btnAdd);
        btnAdd.addActionListener(e -> showAddUserDialog());

        JButton btnDelete = new JButton("Delete Selected");
        StyleUtils.applySecondaryButtonStyle(btnDelete);
        btnDelete.addActionListener(e -> deleteSelectedUser());

        bottomPanel.add(btnDelete);
        bottomPanel.add(btnAdd);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadUsers() {
        tableModel.setRowCount(0);
        MongoCollection<Document> collection = DatabaseConnection.getInstance().getDatabase().getCollection("Users");
        try (MongoCursor<Document> cursor = collection.find().iterator()) {
            while (cursor.hasNext()) {
                Document doc = cursor.next();
                tableModel.addRow(new Object[]{
                        doc.getString("id"),
                        doc.getString("name"),
                        doc.getString("email"),
                        doc.getString("role")
                });
            }
        }
    }

    private void showAddUserDialog() {
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "Add User", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField textName = new JTextField(20);
        JTextField textEmail = new JTextField(20);
        JPasswordField textPassword = new JPasswordField(20);
        JComboBox<String> comboRole = new JComboBox<>(new String[]{"Student", "Admin", "Teacher"});

        panel.add(new JLabel("Full Name:"));
        panel.add(textName);
        panel.add(Box.createVerticalStrut(10));
        panel.add(new JLabel("Email (Gmail/Other):"));
        panel.add(textEmail);
        panel.add(Box.createVerticalStrut(10));
        panel.add(new JLabel("Password:"));
        panel.add(textPassword);
        panel.add(Box.createVerticalStrut(10));
        panel.add(new JLabel("Role:"));
        panel.add(comboRole);
        panel.add(Box.createVerticalStrut(20));

        JButton saveBtn = new JButton("Save User");
        saveBtn.addActionListener(e -> {
            String name = textName.getText();
            String email = textEmail.getText();
            String password = new String(textPassword.getPassword());
                String role = (String) comboRole.getSelectedItem();

                if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                MongoCollection<Document> usersColl = DatabaseConnection.getInstance().getDatabase().getCollection("Users");
                
                Document newUser = new Document("id", java.util.UUID.randomUUID().toString())
                        .append("name", name)
                        .append("email", email)
                        .append("password", password)
                        .append("role", role)
                        .append("failed_attempts", 0)
                        .append("is_logged_in", false);
                        
                usersColl.insertOne(newUser);
            loadUsers();
            dialog.dispose();
        });

        panel.add(saveBtn);
        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void deleteSelectedUser() {
        int selectedRow = usersTable.getSelectedRow();
        if (selectedRow >= 0) {
            String id = (String) tableModel.getValueAt(selectedRow, 0);
            MongoCollection<Document> coll = DatabaseConnection.getInstance().getDatabase().getCollection("Users");
            coll.deleteOne(new Document("id", id));
            loadUsers();
        } else {
            JOptionPane.showMessageDialog(this, "Please select a user to delete.");
        }
    }
}
