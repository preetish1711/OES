package com.oes.ui.admin;

import com.oes.db.DatabaseConnection;
import com.oes.utils.StyleUtils;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import org.bson.Document;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class StudentResultsPanel extends JPanel {
    private DefaultTableModel tableModel;

    public StudentResultsPanel() {
        setLayout(new BorderLayout());
        setBackground(StyleUtils.SURFACE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initComponents();
    }

    private void initComponents() {
        JLabel title = new JLabel("Student Results");
        title.setFont(StyleUtils.DISPLAY_FONT);
        add(title, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Student Name", "Date", "Score", "Max Marks", "Status"}, 0);
        JTable resultsTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(resultsTable);
        add(scrollPane, BorderLayout.CENTER);
        
        JButton btnRefresh = new JButton("Refresh");
        StyleUtils.applyPrimaryButtonStyle(btnRefresh);
        btnRefresh.addActionListener(e -> refreshData());

        JButton btnDeleteSelected = new JButton("Delete Selected");
        StyleUtils.applySecondaryButtonStyle(btnDeleteSelected);
        btnDeleteSelected.setForeground(StyleUtils.WARNING_COLOR);
        btnDeleteSelected.addActionListener(e -> deleteSelected(resultsTable));

        JButton btnDeleteAll = new JButton("Delete All Results");
        btnDeleteAll.setBackground(StyleUtils.WARNING_COLOR);
        btnDeleteAll.setForeground(Color.WHITE);
        btnDeleteAll.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnDeleteAll.setFocusPainted(false);
        btnDeleteAll.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnDeleteAll.putClientProperty(com.formdev.flatlaf.FlatClientProperties.STYLE, "arc: 6; margin: 8, 16, 8, 16");
        btnDeleteAll.addActionListener(e -> deleteAll());

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(StyleUtils.SURFACE);
        bottomPanel.add(btnDeleteAll);
        bottomPanel.add(btnDeleteSelected);
        bottomPanel.add(btnRefresh);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void deleteSelected(JTable table) {
        int[] selectedRows = table.getSelectedRows();
        if (selectedRows.length == 0) {
            JOptionPane.showMessageDialog(this, "Please select a result row to delete.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete " + selectedRows.length + " selected result(s)? This cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        MongoCollection<Document> resultsColl = DatabaseConnection.getInstance().getDatabase().getCollection("Results");
        // Delete in reverse order so row indices stay valid
        for (int i = selectedRows.length - 1; i >= 0; i--) {
            String resultId = (String) tableModel.getValueAt(selectedRows[i], 0);
            resultsColl.deleteOne(new Document("id", resultId));
            tableModel.removeRow(selectedRows[i]);
        }
        JOptionPane.showMessageDialog(this, "Selected result(s) deleted.", "Done", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteAll() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete ALL student results? This cannot be undone.",
                "Confirm Delete All", JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        MongoCollection<Document> resultsColl = DatabaseConnection.getInstance().getDatabase().getCollection("Results");
        resultsColl.deleteMany(new Document());
        tableModel.setRowCount(0);
        JOptionPane.showMessageDialog(this, "All results have been deleted.", "Done", JOptionPane.INFORMATION_MESSAGE);
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        MongoCollection<Document> resultsColl = DatabaseConnection.getInstance().getDatabase().getCollection("Results");
        MongoCollection<Document> usersColl = DatabaseConnection.getInstance().getDatabase().getCollection("Users");

        // Simple cache for user names
        Map<String, String> userNames = new HashMap<>();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

        try (MongoCursor<Document> cursor = resultsColl.find().iterator()) {
            while (cursor.hasNext()) {
                Document doc = cursor.next();
                String userId = doc.getString("userId");
                
                if (!userNames.containsKey(userId)) {
                    Document userDoc = usersColl.find(new Document("id", userId)).first();
                    userNames.put(userId, userDoc != null ? userDoc.getString("name") : "Unknown");
                }
                
                Date dateObj = doc.getDate("date");
                String dateStr = dateObj != null ? sdf.format(dateObj) : "N/A";

                Boolean violation = doc.getBoolean("violation");
                String status = (violation != null && violation) ? "⚠ CHEATED" : "Completed";
                
                tableModel.addRow(new Object[]{
                        doc.getString("id"),
                        userNames.get(userId),
                        dateStr,
                        doc.getInteger("score"),
                        doc.getInteger("totalQuestions") * 4,
                        status
                });
            }
        }
    }
}
