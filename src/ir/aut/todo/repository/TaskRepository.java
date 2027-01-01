package ir.aut.todo.repository;

import ir.aut.todo.domain.Task;
import java.util.List;
import java.util.Optional;

public interface TaskRepository {
    /**
     * @return a new unique task ID
     * @throws DataAccessException if the store cannot be accessed
     */
    int nextId();

    /**
     * Inserts the task, or replaces the one with the same ID.
     *
     * @throws DataAccessException if the task cannot be stored; the store stays unchanged
     */
    void save(Task task);

    /**
     * @return the task with this ID, or an empty Optional if none exists (never null)
     * @throws DataAccessException if the store cannot be read
     */
    Optional<Task> findById(int id);

    /**
     * @return the tasks of the list ordered by ID; empty if there are none (never null)
     * @throws DataAccessException if the store cannot be read
     */
    List<Task> findByList(int listId);

    /**
     * Removes the task; does nothing if the ID is unknown.
     *
     * @throws DataAccessException if the removal fails; the store stays unchanged
     */
    void deleteById(int id);
}
