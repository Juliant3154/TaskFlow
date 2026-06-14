import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class Task {
    private String description;
    private boolean isDone;

    public Task(String description) {
        this.description = description;
        this.isDone = false;
    }

    public Task(String description, boolean isDone) {
        this.description = description;
        this.isDone = isDone;
    }

    public String getDescription() { return description; }
    public boolean isDone() { return isDone; }
    public void markAsDone() { this.isDone = true; }

    @Override
    public String toString() {
        return (isDone ? "[✓] " : "[ ] ") + description;
    }

    public String toCsv() {
        return description + "," + isDone;
    }
}

public class TaskFlow {
    private static final String FILE_NAME = "tasks.csv";
    private static List<Task> tasks = new ArrayList<>();

    public static void main(String[] args) {
        loadTasksFromFile();
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Welcome to TaskFlow CLI ===");

        while (true) {
            System.out.println("\n1. View Tasks | 2. Add Task | 3. Complete Task | 4. Exit");
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    viewTasks();
                    break;
                case "2":
                    System.out.print("Enter task description: ");
                    String desc = scanner.nextLine();
                    if (!desc.trim().isEmpty()) {
                        tasks.add(new Task(desc));
                        saveTasksToFile();
                    }
                    break;
                case "3":
                    viewTasks();
                    if (tasks.isEmpty()) break;
                    System.out.print("Enter task number to complete: ");
                    try {
                        int index = Integer.parseInt(scanner.nextLine()) - 1;
                        if (index >= 0 && index < tasks.size()) {
                            tasks.get(index).markAsDone();
                            saveTasksToFile();
                            System.out.println("Task updated!");
                        } else {
                            System.out.println("Invalid task number.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Please enter a valid number.");
                    }
                    break;
                case "4":
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    private static void viewTasks() {
        if (tasks.isEmpty()) {
            System.out.println("No tasks found. Add some!");
            return;
        }
        for (int i = 0; i < tasks.size(); i++) {
            System.out.println((i + 1) + ". " + tasks.get(i));
        }
    }

    private static void saveTasksToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Task task : tasks) {
                writer.println(task.toCsv());
            }
        } catch (IOException e) {
            System.out.println("Error saving tasks: " + e.getMessage());
        }
    }

    private static void loadTasksFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    tasks.add(new Task(parts[0], Boolean.parseBoolean(parts[1])));
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading tasks: " + e.getMessage());
        }
    }
}
