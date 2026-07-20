package com.todomanager.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Task {
    private String id;
    private String title;
    private String description;
    private TaskPriority priority;
    private TaskCategory category;
    private TaskStatus status;
    private LocalDate dueDate;
    private LocalDateTime createdAt;

    public Task(String id, String title, String description, TaskPriority priority, 
                TaskCategory category, TaskStatus status, LocalDate dueDate, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.category = category;
        this.status = status;
        this.dueDate = dueDate;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public TaskPriority getPriority() { return priority; }
    public void setPriority(TaskPriority priority) { this.priority = priority; }

    public TaskCategory getCategory() { return category; }
    public void setCategory(TaskCategory category) { this.category = category; }

    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    // Serialization helper to convert object into a CSV row
    public String toCsv() {
        return String.join(";", id, escapeCsv(title), escapeCsv(description), 
                priority.name(), category.name(), status.name(), 
                dueDate.toString(), createdAt.toString());
    }

    // Deserialization helper to rebuild object from a CSV row
    public static Task fromCsv(String line) {
        String[] parts = line.split(";");
        if (parts.length < 8) return null;
        return new Task(
            parts[0],
            unescapeCsv(parts[1]),
            unescapeCsv(parts[2]),
            TaskPriority.valueOf(parts[3]),
            TaskCategory.valueOf(parts[4]),
            TaskStatus.valueOf(parts[5]),
            LocalDate.parse(parts[6]),
            LocalDateTime.parse(parts[7])
        );
    }

    private static String escapeCsv(String input) {
        return input.replace(";", ",");
    }

    private static String unescapeCsv(String input) {
        return input;
    }

    @Override
    public String toString() {
        return String.format("[%s] ID: %s | %s | Cat: %s | Pri: %s | Status: %s | Due: %s",
                id, title, description, category, priority, status, dueDate);
    }
}