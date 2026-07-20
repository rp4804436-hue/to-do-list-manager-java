package com.todomanager.main;

import com.todomanager.exception.TaskNotFoundException;
import com.todomanager.model.*;
import com.todomanager.repository.FileTaskRepository;
import com.todomanager.service.TaskService;
import com.todomanager.utility.InputValidator;

import java.time.LocalDate;
import java.util.List;

public class Main {
    private static TaskService taskService;

    public static void main(String[] args) {
        FileTaskRepository repository = new FileTaskRepository("data/tasks.csv");
        taskService = new TaskService(repository);

        while (true) {
            printMenu();
            int choice = InputValidator.readIntRange("Enter choice: ", 1, 10);
            switch (choice) {
                case 1 -> addTask();
                case 2 -> viewAllTasks();
                case 3 -> updateTaskStatus();
                case 4 -> deleteTask();
                case 5 -> searchTasks();
                case 6 -> filterByStatus();
                case 7 -> viewOverdue();
                case 8 -> viewSortedByDueDate();
                case 9 -> taskService.displaySummary();
                case 10 -> {
                    System.out.println("Exiting To-Do List Manager. All tasks saved safely!");
                    return;
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n========== TO-DO LIST MANAGER ==========");
        System.out.println("1. Add Task");
        System.out.println("2. View All Tasks");
        System.out.println("3. Update Task Status");
        System.out.println("4. Delete Task");
        System.out.println("5. Search Tasks");
        System.out.println("6. Filter Tasks by Status");
        System.out.println("7. View Overdue Tasks");
        System.out.println("8. View Tasks Sorted by Due Date");
        System.out.println("9. View Summary Statistics");
        System.out.println("10. Exit Application");
        System.out.println("========================================");
    }

    private static void addTask() {
        System.out.println("\n--- Add New Task ---");
        String title = InputValidator.readNonEmptyString("Title: ");
        String description = InputValidator.readNonEmptyString("Description: ");
        
        System.out.println("Select Priority: 1. LOW, 2. MEDIUM, 3. HIGH, 4. CRITICAL");
        int pChoice = InputValidator.readIntRange("Priority Option: ", 1, 4);
        TaskPriority priority = TaskPriority.values()[pChoice - 1];

        System.out.println("Select Category: 1. PERSONAL, 2. STUDY, 3. WORK, 4. HEALTH, 5. SHOPPING, 6. OTHER");
        int cChoice = InputValidator.readIntRange("Category Option: ", 1, 6);
        TaskCategory category = TaskCategory.values()[cChoice - 1];

        LocalDate dueDate = InputValidator.readValidDate("Due Date");

        taskService.addTask(title, description, priority, category, dueDate);
        System.out.println("SUCCESS: Task created successfully!");
    }

    private static void viewAllTasks() {
        List<Task> tasks = taskService.getAllTasks();
        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }
        System.out.println("\n--- All Tasks ---");
        tasks.forEach(System.out::println);
    }

    private static void updateTaskStatus() {
        String id = InputValidator.readNonEmptyString("Enter Task ID to update: ");
        System.out.println("Select Status: 1. PENDING, 2. IN_PROGRESS, 3. COMPLETED");
        int choice = InputValidator.readIntRange("Status Option: ", 1, 3);
        TaskStatus status = TaskStatus.values()[choice - 1];

        try {
            taskService.updateTaskStatus(id, status);
            System.out.println("SUCCESS: Task status updated.");
        } catch (TaskNotFoundException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private static void deleteTask() {
        String id = InputValidator.readNonEmptyString("Enter Task ID to delete: ");
        try {
            taskService.deleteTask(id);
            System.out.println("SUCCESS: Task deleted.");
        } catch (TaskNotFoundException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private static void searchTasks() {
        String query = InputValidator.readNonEmptyString("Enter search keyword: ");
        List<Task> results = taskService.searchTasks(query);
        System.out.println("\n--- Search Results ---");
        if (results.isEmpty()) System.out.println("No matching tasks.");
        else results.forEach(System.out::println);
    }

    private static void filterByStatus() {
        System.out.println("Select Status: 1. PENDING, 2. IN_PROGRESS, 3. COMPLETED");
        int choice = InputValidator.readIntRange("Option: ", 1, 3);
        TaskStatus status = TaskStatus.values()[choice - 1];
        List<Task> filtered = taskService.filterByStatus(status);
        System.out.println("\n--- Filtered Tasks ---");
        if (filtered.isEmpty()) System.out.println("No tasks with status: " + status);
        else filtered.forEach(System.out::println);
    }

    private static void viewOverdue() {
        List<Task> overdue = taskService.getOverdueTasks();
        System.out.println("\n--- Overdue Tasks ---");
        if (overdue.isEmpty()) System.out.println("No overdue tasks found!");
        else overdue.forEach(System.out::println);
    }

    private static void viewSortedByDueDate() {
        List<Task> sorted = taskService.getSortedByDueDate();
        System.out.println("\n--- Tasks Sorted by Due Date ---");
        if (sorted.isEmpty()) System.out.println("No tasks found.");
        else sorted.forEach(System.out::println);
    }
}