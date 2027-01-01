package ir.aut.todo.service;

import ir.aut.todo.domain.DomainException;
import ir.aut.todo.domain.ListName;
import ir.aut.todo.domain.Task;
import ir.aut.todo.domain.TaskList;
import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.repository.TaskRepository;
import java.util.List;

public class TaskListService {
    private final TaskListRepository lists;
    private final TaskRepository tasks;
    private final AccessGuard guard;
    private final Session session;

    public TaskListService(TaskListRepository lists, TaskRepository tasks,
                           AccessGuard guard, Session session) {
        this.lists = lists;
        this.tasks = tasks;
        this.guard = guard;
        this.session = session;
    }

    public int create(String rawName) {
        int userId = session.requireUserId();
        ListName name = new ListName(rawName);
        if (lists.findByOwner(userId).stream().anyMatch(l -> l.name().equals(name))) {
            throw new DomainException("You already have a list with this name");
        }
        TaskList list = new TaskList(lists.nextId(), userId, name);
        lists.save(list);
        return list.id();
    }

    public List<ListSummary> summaries() {
        return lists.findByOwner(session.requireUserId()).stream()
                .map(l -> new ListSummary(l.id(), l.name().value(),
                        tasks.findByList(l.id()).stream().filter(Task::isPending).count()))
                .toList();
    }

    public void delete(int listId) {
        guard.ownedList(listId);
        if (!tasks.findByList(listId).isEmpty()) {
            throw new DomainException("Cannot delete: the list still contains tasks");
        }
        lists.deleteById(listId);
    }
}
