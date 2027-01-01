package ir.aut.todo.service;

import ir.aut.todo.domain.DomainException;
import ir.aut.todo.domain.Task;
import ir.aut.todo.domain.TaskList;
import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.repository.TaskRepository;

/** Single place for the ownership rule shared by stories 4-12. */
public class AccessGuard {
    private final TaskListRepository lists;
    private final TaskRepository tasks;
    private final Session session;

    public AccessGuard(TaskListRepository lists, TaskRepository tasks, Session session) {
        this.lists = lists;
        this.tasks = tasks;
        this.session = session;
    }

    public TaskList ownedList(int listId) {
        int userId = session.requireUserId();
        return lists.findById(listId)
                .filter(l -> l.isOwnedBy(userId))
                .orElseThrow(AccessGuard::notFound);
    }

    public Task ownedTask(int taskId) {
        int userId = session.requireUserId();
        return tasks.findById(taskId)
                .filter(t -> lists.findById(t.listId()).map(l -> l.isOwnedBy(userId)).orElse(false))
                .orElseThrow(AccessGuard::notFound);
    }

    private static DomainException notFound() {
        return new DomainException("Item not found");
    }
}
