package ir.aut.todo.model;

import java.time.LocalDate;

public class Task {
    public final int id;
    public final int listId;
    public String title;
    public Priority priority;
    public LocalDate deadline; // null means no deadline
    public boolean done;

    public Task(int id, int listId, String title, Priority priority, LocalDate deadline) {
        this.id = id;
        this.listId = listId;
        this.title = title;
        this.priority = priority;
        this.deadline = deadline;
    }
}
