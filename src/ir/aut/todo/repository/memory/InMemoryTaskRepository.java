package ir.aut.todo.repository.memory;

import ir.aut.todo.domain.Task;
import ir.aut.todo.repository.TaskRepository;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class InMemoryTaskRepository implements TaskRepository {
    private final Map<Integer, Task> tasks = new TreeMap<>();
    private int lastId;

    @Override public int nextId() { return ++lastId; }

    @Override public void save(Task task) { tasks.put(task.id(), task); }

    @Override public Optional<Task> findById(int id) { return Optional.ofNullable(tasks.get(id)); }

    @Override public List<Task> findByList(int listId) {
        return tasks.values().stream().filter(t -> t.listId() == listId).toList();
    }

    @Override public void deleteById(int id) { tasks.remove(id); }
}
