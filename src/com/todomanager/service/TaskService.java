package com.todomanager.service;

import com.todomanager.exception.TaskNotFoundException;
import com.todomanager.model.*;
import com.todomanager.repository.FileTaskRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class TaskService {
    private final List<Task> tasks;
    private final FileTaskRepository repository;

    public TaskService(FileTaskRepository repository) {
        this.repository = repository;
        this.tasks = repository.loadTasks();
    }

    public void addTask(String title, String description, TaskPriority priority, TaskCategory category, LocalDate dueDate) {
        String id = UUID.randomUUID().toString().substring(0, 8);
        Task task = new Task(id, title, description, priority, category, TaskStatus.PENDING, dueDate, LocalDateTime.now());
        tasks.add(task);
        save();
    }

    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks);
    }

    public Task getTaskById(String id) throws TaskNotFoundException {
        return tasks.stream()
                .filter(t -> t.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElseThrow(() -> new TaskNotFoundException("Task with ID " + id + " not found."));
    }

    public void updateTaskStatus(String id, TaskStatus status) throws TaskNotFoundException {
        Task task = getTaskById(id);
        task.setStatus(status);
        save();
    }

    public void deleteTask(String id) throws TaskNotFoundException {
        Task task = getTaskById(id);
        tasks.remove(task);
        save();
    }

    public List<Task> searchTasks(String keyword) {
        return tasks.stream()
                .filter(t -> t.getTitle().toLowerCase().contains(keyword.toLowerCase()) || 
                             t.getDescription().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Task> filterByStatus(TaskStatus status) {
        return tasks.stream()
                .filter(t -> t.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<Task> getOverdueTasks() {
        return tasks.stream()
                .filter(t -> t.getStatus() != TaskStatus.COMPLETED && t.getDueDate().isBefore(LocalDate.now()))
                .collect(Collectors.toList());
    }

    public List<Task> getSortedByDueDate() {
        return tasks.stream()
                .sorted(Comparator.comparing(Task::getDueDate))
                .collect(Collectors.toList());
    }

    public void displaySummary() {
        long total = tasks.size();
        long completed = tasks.stream().filter(t -> t.getStatus() == TaskStatus.COMPLETED).count();
        long pending = tasks.stream().filter(t -> t.getStatus() == TaskStatus.PENDING).count();
        long overdue = getOverdueTasks().size();

        System.out.println("\n========== TASK SUMMARY ==========");
        System.out.println("Total Tasks     : " + total);
        System.out.println("Completed Tasks : " + completed);
        System.out.println("Pending Tasks   : " + pending);
        System.out.println("Overdue Tasks   : " + overdue);
        System.out.println("==================================");
    }

    private void save() {
        repository.saveTasks(tasks);
    }
}