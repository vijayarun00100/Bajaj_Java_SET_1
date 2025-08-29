package com.example.webhooksolver.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sql_problems")
public class SqlProblem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "problem_description", columnDefinition = "TEXT")
    private String problemDescription;
    
    @Column(name = "sql_query", columnDefinition = "TEXT")
    private String sqlQuery;
    
    @Column(name = "result", columnDefinition = "TEXT")
    private String result;
    
    @Column(name = "webhook_url")
    private String webhookUrl;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "solved_at")
    private LocalDateTime solvedAt;
    
    @Column(name = "status")
    private String status; // PENDING, SOLVED, FAILED

    // Default constructor
    public SqlProblem() {
        this.createdAt = LocalDateTime.now();
        this.status = "PENDING";
    }

    // Constructor with parameters
    public SqlProblem(String problemDescription, String webhookUrl) {
        this();
        this.problemDescription = problemDescription;
        this.webhookUrl = webhookUrl;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProblemDescription() {
        return problemDescription;
    }

    public void setProblemDescription(String problemDescription) {
        this.problemDescription = problemDescription;
    }

    public String getSqlQuery() {
        return sqlQuery;
    }

    public void setSqlQuery(String sqlQuery) {
        this.sqlQuery = sqlQuery;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getWebhookUrl() {
        return webhookUrl;
    }

    public void setWebhookUrl(String webhookUrl) {
        this.webhookUrl = webhookUrl;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getSolvedAt() {
        return solvedAt;
    }

    public void setSolvedAt(LocalDateTime solvedAt) {
        this.solvedAt = solvedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "SqlProblem{" +
                "id=" + id +
                ", problemDescription='" + problemDescription + '\'' +
                ", sqlQuery='" + sqlQuery + '\'' +
                ", result='" + result + '\'' +
                ", webhookUrl='" + webhookUrl + '\'' +
                ", createdAt=" + createdAt +
                ", solvedAt=" + solvedAt +
                ", status='" + status + '\'' +
                '}';
    }
} 