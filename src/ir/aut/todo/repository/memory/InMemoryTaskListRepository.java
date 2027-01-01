package ir.aut.todo.repository.memory;

import ir.aut.todo.domain.TaskList;
import ir.aut.todo.repository.TaskListRepository;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class InMemoryTaskListRepository implements TaskListRepository {
    private final Map<Integer, TaskList> lists = new TreeMap<>();
    private int lastId;

    @Override public int nextId() { return ++lastId; }

    @Override public void save(TaskList list) { lists.put(list.id(), list); }

    @Override public Optional<TaskList> findById(int id) { return Optional.ofNullable(lists.get(id)); }

    @Override public List<TaskList> findByOwner(int ownerId) {
        return lists.values().stream().filter(l -> l.isOwnedBy(ownerId)).toList();
    }

    @Override public void deleteById(int id) { lists.remove(id); }
}
