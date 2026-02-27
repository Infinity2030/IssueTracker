package com.example.issuetracker.model;

import java.time.LocalDate;

public class Ticket {
    private int id;
    private String type;
    private String title;
    private String description;
    private String priority;
    private String status;
    private LocalDate created;

    public Ticket(int id, String type, String title, String description,
                  String priority, String status, LocalDate created) {
        this.id = id;
        this.type = type;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.created = created;
    }

    public int getId() { return id; }
    public String getType() { return type; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getPriority() { return priority; }
    public String getStatus() { return status; }
    public LocalDate getCreated() { return created; }

    public void setType(String type) { this.type = type; }
    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setPriority(String priority) { this.priority = priority; }
    public void setStatus(String status) { this.status = status; }
}