package ir.aut.todo.service;

import ir.aut.todo.domain.Deadline;
import ir.aut.todo.domain.Priority;
import ir.aut.todo.domain.Task;
import ir.aut.todo.domain.TaskStatus;
import ir.aut.todo.domain.TaskTitle;
import ir.aut.todo.repository.TaskRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class TaskService {
    private final TaskRepository tasks;
    private final AccessGuard guard;
    private final Clock clock;

    public TaskService(TaskRepository tasks, AccessGuard guard, Clock clock) {
        this.tasks = tasks;
        this.guard = guard;
        this.clock = clock;
    }

    /** Fails early (before more input is requested) if the list is not accessible. */
    public void checkList(int listId) {
        guard.ownedList(listId);
    }

    public void checkTask(int taskId) {
        guard.ownedTask(taskId);
    }

    public void checkEditable(int taskId) {
        guard.ownedTask(taskId).ensureEditable();
    }

    public int add(int listId, String title, String priority, String deadline) {
        guard.ownedList(listId);
        TaskTitle newTitle = new TaskTitle(title);
        Priority newPriority = Priority.parse(priority);
        Optional<Deadline> newDeadline = parseDeadline(deadline);
        Task task = new Task(tasks.nextId(), listId, newTitle, newPriority, newDeadline,
                TaskStatus.PENDING);
        tasks.save(task);
        return task.id();
    }

    public List<Task> tasksOf(int listId) {
        guard.ownedList(listId);
        return tasks.findByList(listId);
    }

    /** Empty input keeps the old value; "-" removes the deadline. */
    public void edit(int taskId, String title, String priority, String deadline) {
        Task task = guard.ownedTask(taskId);
        task.ensureEditable();
        // All values are validated before the single save, so the edit is atomic.
        TaskTitle newTitle = title.isEmpty() ? task.title() : new TaskTitle(title);
        Priority newPriority = priority.isEmpty() ? task.priority() : Priority.parse(priority);
        Optional<Deadline> newDeadline;
        if (deadline.isEmpty()) newDeadline = task.deadline();
        else if (deadline.trim().equals("-")) newDeadline = Optional.empty();
        else newDeadline = parseDeadline(deadline);
        tasks.save(task.edit(newTitle, newPriority, newDeadline));
    }

    public void changeStatus(int taskId, String status) {
        Task task = guard.ownedTask(taskId);
        tasks.save(task.changeStatus(TaskStatus.parse(status)));
    }

    public void delete(int taskId) {
        guard.ownedTask(taskId);
        tasks.deleteById(taskId);
    }

    private Optional<Deadline> parseDeadline(String raw) {
        if (raw.isBlank()) return Optional.empty();
        return Optional.of(Deadline.parseNew(raw, LocalDate.now(clock)));
    }
}
