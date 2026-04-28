package com.oes.models;

import java.util.Date;

public class Result {
    private String id;
    private String userId;
    private int score;
    private int totalQuestions;
    private Date date;

    public Result() {}

    public Result(String id, String userId, int score, int totalQuestions, Date date) {
        this.id = id;
        this.userId = userId;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.date = date;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }

    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }
}
