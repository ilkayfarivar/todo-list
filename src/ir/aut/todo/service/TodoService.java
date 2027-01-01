package ir.aut.todo.service;

import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.User;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TodoService {
    private final Map<String, User> users = new LinkedHashMap<>();
    private final Map<Integer, TaskList> lists = new LinkedHashMap<>();
    private final Map<Integer, Task> tasks = new LinkedHashMap<>();
    private final Clock clock;
    private User currentUser;
    private int nextUserId = 1;
    private int nextListId = 1;
    private int nextTaskId = 1;

    public TodoService(Clock clock) {
        this.clock = clock;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public void register(String username, String password) {
        String name = username.trim();
        if (name.isEmpty()) throw new AppException("Username is required");
        if (password.isEmpty()) throw new AppException("Password is required");
        if (password.codePointCount(0, password.length()) < 8) {
            throw new AppException("Password must be at least 8 characters");
        }
        if (users.containsKey(name)) throw new AppException("Username is already taken");
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        users.put(name, new User(nextUserId++, name, salt, hash(password, salt)));
    }

    public void login(String username, String password) {
        User user = users.get(username.trim());
        if (user == null || password.isEmpty()
                || !MessageDigest.isEqual(user.passwordHash, hash(password, user.salt))) {
            throw new AppException("Invalid username or password");
        }
        currentUser = user;
    }

    public void logout() {
        requireLogin();
        currentUser = null;
    }

    public TaskList createList(String rawName) {
        requireLogin();
        String name = rawName.trim();
        int length = name.codePointCount(0, name.length());
        if (length < 1 || length > 40) throw new AppException("List name must be 1 to 40 characters");
        for (TaskList list : myLists()) {
            if (list.name.equals(name)) throw new AppException("You already have a list with this name");
        }
        TaskList list = new TaskList(nextListId++, currentUser.id, name);
        lists.put(list.id, list);
        return list;
    }

    public List<TaskList> myLists() {
        requireLogin();
        List<TaskList> result = new ArrayList<>();
        for (TaskList list : lists.values()) {
            if (list.ownerId == currentUser.id) result.add(list);
        }
        return result;
    }

    public int pendingCount(int listId) {
        int count = 0;
        for (Task task : tasksOf(listId)) {
            if (!task.done) count++;
        }
        return count;
    }

    public void deleteList(int listId) {
        getList(listId);
        if (!tasksOf(listId).isEmpty()) {
            throw new AppException("Cannot delete: the list still contains tasks");
        }
        lists.remove(listId);
    }

    public TaskList getList(int listId) {
        requireLogin();
        TaskList list = lists.get(listId);
        if (list == null || list.ownerId != currentUser.id) throw new AppException("Item not found");
        return list;
    }

    public Task getTask(int taskId) {
        requireLogin();
        Task task = tasks.get(taskId);
        if (task == null || lists.get(task.listId).ownerId != currentUser.id) {
            throw new AppException("Item not found");
        }
        return task;
    }

    public List<Task> tasksOf(int listId) {
        getList(listId);
        List<Task> result = new ArrayList<>();
        for (Task task : tasks.values()) {
            if (task.listId == listId) result.add(task);
        }
        return result;
    }

    public Task addTask(int listId, String title, String priority, String deadline) {
        getList(listId);
        Task task = new Task(nextTaskId, listId, checkTitle(title), parsePriority(priority),
                parseDeadline(deadline));
        nextTaskId++;
        tasks.put(task.id, task);
        return task;
    }

    public Task getEditableTask(int taskId) {
        Task task = getTask(taskId);
        if (task.done) throw new AppException("Only pending tasks can be edited");
        return task;
    }

    /** Empty input keeps the old value; "-" removes the deadline. */
    public void editTask(int taskId, String title, String priority, String deadline) {
        Task task = getEditableTask(taskId);
        // Validate everything before changing anything.
        String newTitle = title.isEmpty() ? task.title : checkTitle(title);
        Priority newPriority = priority.isEmpty() ? task.priority : parsePriority(priority);
        LocalDate newDeadline = task.deadline;
        if (deadline.trim().equals("-")) newDeadline = null;
        else if (!deadline.isEmpty()) newDeadline = parseDeadline(deadline);
        task.title = newTitle;
        task.priority = newPriority;
        task.deadline = newDeadline;
    }

    public void setDone(int taskId, boolean done) {
        Task task = getTask(taskId);
        if (task.done == done) {
            throw new AppException("The task is already " + (done ? "done" : "pending"));
        }
        task.done = done;
    }

    public void deleteTask(int taskId) {
        getTask(taskId);
        tasks.remove(taskId);
    }

    public List<Task> overdueTasks() {
        requireLogin();
        LocalDate today = LocalDate.now(clock);
        List<Task> result = new ArrayList<>();
        for (Task task : tasks.values()) {
            if (lists.get(task.listId).ownerId == currentUser.id && !task.done
                    && task.deadline != null && task.deadline.isBefore(today)) {
                result.add(task);
            }
        }
        result.sort(Comparator.<Task, LocalDate>comparing(t -> t.deadline).thenComparingInt(t -> t.id));
        return result;
    }

    private void requireLogin() {
        if (currentUser == null) throw new AppException("Please log in first");
    }

    private String checkTitle(String raw) {
        String title = raw.trim();
        int length = title.codePointCount(0, title.length());
        if (length < 1 || length > 80) throw new AppException("Task title must be 1 to 80 characters");
        return title;
    }

    private Priority parsePriority(String raw) {
        try {
            return Priority.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new AppException("Priority must be low, medium or high");
        }
    }

    private LocalDate parseDeadline(String raw) {
        if (raw.trim().isEmpty()) return null;
        LocalDate date;
        try {
            date = LocalDate.parse(raw.trim());
        } catch (DateTimeParseException e) {
            throw new AppException("Invalid date: use YYYY-MM-DD");
        }
        if (date.isBefore(LocalDate.now(clock))) throw new AppException("Deadline cannot be in the past");
        return date;
    }

    private static byte[] hash(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 65_536, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing is not available", e);
        }
    }
}
