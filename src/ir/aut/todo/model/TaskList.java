package ir.aut.todo.model;

public class TaskList {
    public final int id;
    public final int ownerId;
    public final String name;

    public TaskList(int id, int ownerId, String name) {
        this.id = id;
        this.ownerId = ownerId;
        this.name = name;
    }
}
