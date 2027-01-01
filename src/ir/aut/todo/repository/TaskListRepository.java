package ir.aut.todo.repository;

import ir.aut.todo.domain.TaskList;
import java.util.List;
import java.util.Optional;

public interface TaskListRepository {
    /**
     * @return a new unique list ID
     * @throws DataAccessException if the store cannot be accessed
     */
    int nextId();

    /**
     * Inserts the list, or replaces the one with the same ID.
     *
     * @throws DataAccessException if the list cannot be stored; the store stays unchanged
     */
    void save(TaskList list);

    /**
     * @return the list with this ID, or an empty Optional if none exists (never null)
     * @throws DataAccessException if the store cannot be read
     */
    Optional<TaskList> findById(int id);

    /**
     * @return the owner's lists ordered by ID; empty if there are none (never null)
     * @throws DataAccessException if the store cannot be read
     */
    List<TaskList> findByOwner(int ownerId);

    /**
     * Removes the list; does nothing if the ID is unknown.
     *
     * @throws DataAccessException if the removal fails; the store stays unchanged
     */
    void deleteById(int id);
}
