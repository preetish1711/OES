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

public class ManageQuestionsPanel extends JPanel {
    private DefaultTableModel tableModel;
    private JTable questionsTable;

    public ManageQuestionsPanel() {
        setLayout(new BorderLayout());
        setBackground(StyleUtils.SURFACE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initComponents();
        loadQuestions();
    }

    private void initComponents() {
        JLabel title = new JLabel("Manage Questions");
        title.setFont(StyleUtils.DISPLAY_FONT);
        add(title, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Question", "Opt 1", "Opt 2", "Opt 3", "Opt 4", "Correct"}, 0);
        questionsTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(questionsTable);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(StyleUtils.SURFACE);

        JButton btnAdd = new JButton("Add Question");
        StyleUtils.applyPrimaryButtonStyle(btnAdd);
        btnAdd.addActionListener(e -> showAddQuestionDialog());

        JButton btnDelete = new JButton("Delete Selected");
        StyleUtils.applySecondaryButtonStyle(btnDelete);
        btnDelete.addActionListener(e -> deleteSelectedQuestion());

        bottomPanel.add(btnDelete);
        bottomPanel.add(btnAdd);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadQuestions() {
        tableModel.setRowCount(0);
        MongoCollection<Document> collection = DatabaseConnection.getInstance().getDatabase().getCollection("Questions");
        try (MongoCursor<Document> cursor = collection.find().iterator()) {
            while (cursor.hasNext()) {
                Document doc = cursor.next();
                tableModel.addRow(new Object[]{
                        doc.getString("id"),
                        doc.getString("question"),
                        doc.getString("option1"),
                        doc.getString("option2"),
                        doc.getString("option3"),
                        doc.getString("option4"),
                        doc.getString("correctAnswer")
                });
            }
        }
    }

    private void showAddQuestionDialog() {
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "Add Question", true);
        dialog.setSize(400, 450);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField textQuestion = new JTextField(20);
        JTextField textOpt1 = new JTextField(20);
        JTextField textOpt2 = new JTextField(20);
        JTextField textOpt3 = new JTextField(20);
        JTextField textOpt4 = new JTextField(20);
        JComboBox<String> comboCorrect = new JComboBox<>(new String[]{"Option 1", "Option 2", "Option 3", "Option 4"});

        panel.add(new JLabel("Question:"));
        panel.add(textQuestion);
        panel.add(new JLabel("Option 1:"));
        panel.add(textOpt1);
        panel.add(new JLabel("Option 2:"));
        panel.add(textOpt2);
        panel.add(new JLabel("Option 3:"));
        panel.add(textOpt3);
        panel.add(new JLabel("Option 4:"));
        panel.add(textOpt4);
        panel.add(new JLabel("Correct Answer:"));
        panel.add(comboCorrect);

        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(e -> {
            String q = textQuestion.getText();
            String o1 = textOpt1.getText();
            String o2 = textOpt2.getText();
            String o3 = textOpt3.getText();
            String o4 = textOpt4.getText();
            String c = (String) comboCorrect.getSelectedItem();
            
            // map combo to actual option string
            String corrVal = o1;
            if (c.equals("Option 2")) corrVal = o2;
            else if (c.equals("Option 3")) corrVal = o3;
            else if (c.equals("Option 4")) corrVal = o4;

            MongoCollection<Document> coll = DatabaseConnection.getInstance().getDatabase().getCollection("Questions");
            Document doc = new Document("id", UUID.randomUUID().toString())
                .append("question", q)
                .append("option1", o1)
                .append("option2", o2)
                .append("option3", o3)
                .append("option4", o4)
                .append("correctAnswer", corrVal);
            
            coll.insertOne(doc);
            loadQuestions();
            dialog.dispose();
        });

        panel.add(Box.createVerticalStrut(20));
        panel.add(saveBtn);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void deleteSelectedQuestion() {
        int selectedRow = questionsTable.getSelectedRow();
        if (selectedRow >= 0) {
            String id = (String) tableModel.getValueAt(selectedRow, 0);
            MongoCollection<Document> coll = DatabaseConnection.getInstance().getDatabase().getCollection("Questions");
            coll.deleteOne(new Document("id", id));
            loadQuestions();
        } else {
            JOptionPane.showMessageDialog(this, "Please select a question to delete.");
        }
    }
}
