package com.oes.ui.student;

import com.oes.db.DatabaseConnection;
import com.oes.models.Question;
import com.oes.models.User;
import com.oes.utils.StyleUtils;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import org.bson.Document;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

public class ExamScreen extends JFrame {
    private User student;
    private JFrame dashboard;
    private List<Question> questions;
    private int currentQuestionIndex = 0;
    private int score = 0;
    private int correctCount = 0;
    private int incorrectCount = 0;
    
    private JLabel questionLabel;
    private JRadioButton opt1Radio;
    private JRadioButton opt2Radio;
    private JRadioButton opt3Radio;
    private JRadioButton opt4Radio;
    private ButtonGroup btnGroup;
    private JLabel timerLabel;
    private int timeLeft = 60 * 15; // 15 minutes timer
    private Timer timer;
    private JProgressBar progressBar;

    public ExamScreen(User student, JFrame dashboard) {
        this.student = student;
        this.dashboard = dashboard;
        
        loadQuestions();

        setTitle("OES - Examination - Anti-Cheat Lockdown Active");
        setUndecorated(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setAlwaysOnTop(true);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        getContentPane().setBackground(StyleUtils.SURFACE);
        
        initComponents();
        startTimer();

        // Anti-Cheat Window Focus tracking
        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowLostFocus(WindowEvent e) {
                // Instantly terminate test and mark cheating
                finishExam(true);
            }
        });
    }

    private void loadQuestions() {
        questions = new ArrayList<>();
        MongoCollection<Document> coll = DatabaseConnection.getInstance().getDatabase().getCollection("Questions");
        try (MongoCursor<Document> cursor = coll.find().iterator()) {
            while (cursor.hasNext()) {
                Document doc = cursor.next();
                questions.add(new Question(
                        doc.getString("id"),
                        doc.getString("question"),
                        doc.getString("option1"),
                        doc.getString("option2"),
                        doc.getString("option3"),
                        doc.getString("option4"),
                        doc.getString("correctAnswer")
                ));
            }
        }
        java.util.Collections.shuffle(questions);
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 80, 20, 80));
        mainPanel.setBackground(StyleUtils.SURFACE);
        
        // Block right-clicks and copy-paste generically using MouseListener filtering
        mainPanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    e.consume();
                }
            }
        });

        // Header (Timer & Info)
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(StyleUtils.SURFACE);
        
        JPanel topInfo = new JPanel(new BorderLayout());
        topInfo.setBackground(StyleUtils.SURFACE);
        JLabel title = new JLabel("Exam In Progress | Do not exit full screen");
        title.setFont(StyleUtils.DISPLAY_FONT);
        timerLabel = new JLabel("Time Left: 15:00");
        timerLabel.setFont(StyleUtils.TITLE_FONT);
        timerLabel.setForeground(StyleUtils.WARNING_COLOR);
        
        topInfo.add(title, BorderLayout.WEST);
        topInfo.add(timerLabel, BorderLayout.EAST);
        
        progressBar = new JProgressBar(0, questions.size());
        progressBar.setValue(0);
        progressBar.setStringPainted(true);
        progressBar.setForeground(StyleUtils.SUCCESS_COLOR);

        headerPanel.add(topInfo);
        headerPanel.add(Box.createVerticalStrut(15));
        headerPanel.add(progressBar);
        headerPanel.add(Box.createVerticalStrut(20));
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Question Card
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        StyleUtils.applyCardStyle(cardPanel);

        questionLabel = new JLabel();
        questionLabel.setFont(StyleUtils.TITLE_FONT);
        
        opt1Radio = new JRadioButton();
        opt2Radio = new JRadioButton();
        opt3Radio = new JRadioButton();
        opt4Radio = new JRadioButton();
        
        Font optFont = StyleUtils.BODY_FONT;
        opt1Radio.setFont(optFont); opt1Radio.setBackground(StyleUtils.SURFACE_CONTAINER_LOWEST);
        opt2Radio.setFont(optFont); opt2Radio.setBackground(StyleUtils.SURFACE_CONTAINER_LOWEST);
        opt3Radio.setFont(optFont); opt3Radio.setBackground(StyleUtils.SURFACE_CONTAINER_LOWEST);
        opt4Radio.setFont(optFont); opt4Radio.setBackground(StyleUtils.SURFACE_CONTAINER_LOWEST);

        btnGroup = new ButtonGroup();
        btnGroup.add(opt1Radio);
        btnGroup.add(opt2Radio);
        btnGroup.add(opt3Radio);
        btnGroup.add(opt4Radio);

        cardPanel.add(questionLabel);
        cardPanel.add(Box.createVerticalStrut(20));
        cardPanel.add(opt1Radio);
        cardPanel.add(Box.createVerticalStrut(10));
        cardPanel.add(opt2Radio);
        cardPanel.add(Box.createVerticalStrut(10));
        cardPanel.add(opt3Radio);
        cardPanel.add(Box.createVerticalStrut(10));
        cardPanel.add(opt4Radio);

        // Marking Scheme Label
        JPanel markingPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        markingPanel.setBackground(StyleUtils.SURFACE_CONTAINER_LOWEST);
        JLabel correctLabel = new JLabel("✓ Correct: +4");
        correctLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        correctLabel.setForeground(StyleUtils.SUCCESS_COLOR);
        JLabel incorrectLabel = new JLabel("✗ Incorrect: -1");
        incorrectLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        incorrectLabel.setForeground(StyleUtils.WARNING_COLOR);
        markingPanel.add(correctLabel);
        markingPanel.add(incorrectLabel);
        cardPanel.add(Box.createVerticalStrut(15));
        cardPanel.add(markingPanel);

        mainPanel.add(cardPanel, BorderLayout.CENTER);

        // Footer Actions
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footerPanel.setBackground(StyleUtils.SURFACE);
        
        JButton btnNext = new JButton("Next");
        StyleUtils.applyPrimaryButtonStyle(btnNext);
        btnNext.addActionListener(e -> nextQuestion());
        
        footerPanel.add(btnNext);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        add(mainPanel);
        
        showQuestion();
    }

    private void showQuestion() {
        if (currentQuestionIndex < questions.size()) {
            Question q = questions.get(currentQuestionIndex);
            questionLabel.setText("Q" + (currentQuestionIndex + 1) + ". " + q.getQuestion());
            opt1Radio.setText(q.getOption1());
            opt2Radio.setText(q.getOption2());
            opt3Radio.setText(q.getOption3());
            opt4Radio.setText(q.getOption4());
            btnGroup.clearSelection();
            
            progressBar.setValue(currentQuestionIndex);
            progressBar.setString((currentQuestionIndex) + " / " + questions.size());
        } else {
            finishExam(false);
        }
    }

    private void nextQuestion() {
        // Check answer
        if (currentQuestionIndex < questions.size()) {
            Question q = questions.get(currentQuestionIndex);
            String selected = null;
            if (opt1Radio.isSelected()) selected = opt1Radio.getText();
            else if (opt2Radio.isSelected()) selected = opt2Radio.getText();
            else if (opt3Radio.isSelected()) selected = opt3Radio.getText();
            else if (opt4Radio.isSelected()) selected = opt4Radio.getText();

            if (selected != null) {
                if (selected.equals(q.getCorrectAnswer())) {
                    score += 4;
                    correctCount++;
                } else {
                    score -= 1;
                    incorrectCount++;
                }
            }
        }
        
        currentQuestionIndex++;
        if (currentQuestionIndex < questions.size()) {
            showQuestion();
        } else {
            finishExam(false);
        }
    }

    private void startTimer() {
        timer = new Timer(1000, e -> {
            timeLeft--;
            int mins = timeLeft / 60;
            int secs = timeLeft % 60;
            timerLabel.setText(String.format("Time Left: %02d:%02d", mins, secs));
            if (timeLeft <= 0) {
                timer.stop();
                finishExam(false);
            }
        });
        timer.start();
    }

    private void finishExam(boolean strictViolation) {
        if (timer != null) timer.stop();
        
        // Remove focus listener to avoid infinite loop of triggering
        for (java.awt.event.WindowFocusListener l : getWindowFocusListeners()) {
            removeWindowFocusListener(l);
        }

        // Save Result
        MongoCollection<Document> coll = DatabaseConnection.getInstance().getDatabase().getCollection("Results");
        Document res = new Document("id", java.util.UUID.randomUUID().toString())
            .append("userId", student.getId())
            .append("score", strictViolation ? 0 : score)
            .append("totalQuestions", questions.size())
            .append("violation", strictViolation)
            .append("date", new java.util.Date());
        coll.insertOne(res);
        
        new ResultScreen(student, strictViolation ? 0 : score, questions.size(), dashboard, strictViolation, strictViolation ? 0 : correctCount, strictViolation ? 0 : incorrectCount).setVisible(true);
        this.dispose();
    }
}
