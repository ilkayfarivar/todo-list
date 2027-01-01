package ir.aut.todo.repository;

import ir.aut.todo.domain.User;
import ir.aut.todo.domain.Username;
import java.util.Optional;

public interface UserRepository {
    /**
     * @return a new unique user ID
     * @throws DataAccessException if the store cannot be accessed
     */
    int nextId();

    /**
     * Inserts the user, or replaces the one with the same ID.
     *
     * @throws DataAccessException if the user cannot be stored; the store stays unchanged
     */
    void save(User user);

    /**
     * @return the user with this username, or an empty Optional if none exists (never null)
     * @throws DataAccessException if the store cannot be read
     */
    Optional<User> findByUsername(Username username);
}
