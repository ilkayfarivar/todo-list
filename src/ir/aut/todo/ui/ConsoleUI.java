package ir.aut.todo.ui;

import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.service.AppException;
import ir.aut.todo.service.TodoService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Locale;

public class ConsoleUI {
    private final TodoService service;
    private final BufferedReader in;
    private final PrintStream out;
    private boolean closed;

    public ConsoleUI(TodoService service, BufferedReader in, PrintStream out) {
        this.service = service;
        this.in = in;
        this.out = out;
    }

    public void run() {
        while (!closed) {
            boolean loggedIn = service.isLoggedIn();
            printMenu(loggedIn);
            String choice = ask("Choice").trim();
            if (closed || choice.equals("0")) break;
            try {
                if (loggedIn) userAction(choice);
                else guestAction(choice);
            } catch (AppException e) {
                out.println(e.getMessage());
            }
        }
        out.println("Goodbye");
    }

    private void printMenu(boolean loggedIn) {
        out.println();
        if (loggedIn) {
            out.println("1) Create list");
            out.println("2) View lists");
            out.println("3) Delete list");
            out.println("4) Add task");
            out.println("5) View tasks of a list");
            out.println("6) Edit task");
            out.println("7) Change task status");
            out.println("8) Delete task");
            out.println("9) View overdue tasks");
            out.println("10) Log out");
        } else {
            out.println("1) Register");
            out.println("2) Log in");
        }
        out.println("0) Exit");
    }

    private void guestAction(String choice) {
        switch (choice) {
            case "1" -> {
                String username = ask("Username");
                String password = ask("Password");
                service.register(username, password);
                out.println("Registration successful");
            }
            case "2" -> {
                String username = ask("Username");
                String password = ask("Password");
                service.login(username, password);
                out.println("Login successful");
            }
            default -> out.println("Invalid option");
        }
    }

    private void userAction(String choice) {
        switch (choice) {
            case "1" -> {
                TaskList list = service.createList(ask("List name"));
                out.println("List created (ID " + list.id + ")");
            }
            case "2" -> viewLists();
            case "3" -> {
                service.deleteList(askId("List ID"));
                out.println("List deleted");
            }
            case "4" -> addTask();
            case "5" -> viewTasks();
            case "6" -> editTask();
            case "7" -> changeStatus();
            case "8" -> deleteTask();
            case "9" -> viewOverdue();
            case "10" -> {
                service.logout();
                out.println("Logged out");
            }
            default -> out.println("Invalid option");
        }
    }

    private void viewLists() {
        List<TaskList> lists = service.myLists();
        if (lists.isEmpty()) out.println("You have no lists yet");
        for (TaskList list : lists) {
            out.println("#" + list.id + " " + list.name + " | pending: " + service.pendingCount(list.id));
        }
    }

    private void addTask() {
        int listId = askId("List ID");
        service.getList(listId);
        String title = ask("Title");
        String priority = ask("Priority (low/medium/high)");
        String deadline = ask("Deadline (YYYY-MM-DD, blank = none)");
        Task task = service.addTask(listId, title, priority, deadline);
        out.println("Task added (ID " + task.id + ")");
    }

    private void viewTasks() {
        List<Task> tasks = service.tasksOf(askId("List ID"));
        if (tasks.isEmpty()) out.println("This list has no tasks");
        for (Task task : tasks) {
            out.println(format(task) + " | " + (task.done ? "done" : "pending"));
        }
    }

    private void editTask() {
        int taskId = askId("Task ID");
        service.getEditableTask(taskId);
        String title = ask("New title (blank = keep)");
        String priority = ask("New priority (blank = keep)");
        String deadline = ask("New deadline (YYYY-MM-DD, blank = keep, - = remove)");
        service.editTask(taskId, title, priority, deadline);
        out.println("Task updated");
    }

    private void changeStatus() {
        int taskId = askId("Task ID");
        service.getTask(taskId);
        String status = ask("New status (done/pending)").trim().toLowerCase(Locale.ROOT);
        if (!status.equals("done") && !status.equals("pending")) {
            throw new AppException("Status must be done or pending");
        }
        service.setDone(taskId, status.equals("done"));
        out.println("Task status updated");
    }

    private void deleteTask() {
        int taskId = askId("Task ID");
        service.getTask(taskId);
        if (ask("Delete this task? (y/n)").trim().equalsIgnoreCase("y")) {
            service.deleteTask(taskId);
            out.println("Task deleted");
        } else {
            out.println("Deletion cancelled");
        }
    }

    private void viewOverdue() {
        List<Task> tasks = service.overdueTasks();
        if (tasks.isEmpty()) out.println("No overdue tasks");
        for (Task task : tasks) {
            out.println("[" + service.getList(task.listId).name + "] " + format(task));
        }
    }

    private String format(Task task) {
        String deadline = task.deadline == null ? "No deadline" : task.deadline.toString();
        return "#" + task.id + " " + task.title + " | " + task.priority.name().toLowerCase(Locale.ROOT)
                + " | " + deadline;
    }

    private int askId(String label) {
        try {
            return Integer.parseInt(ask(label).trim());
        } catch (NumberFormatException e) {
            return -1; // an ID that never exists
        }
    }

    private String ask(String label) {
        out.println(label + ":");
        try {
            String line = in.readLine();
            if (line == null) {
                closed = true;
                return "";
            }
            return line;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
