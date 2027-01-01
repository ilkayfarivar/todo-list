package ir.aut.todo.repository.memory;

import ir.aut.todo.domain.User;
import ir.aut.todo.domain.Username;
import ir.aut.todo.repository.UserRepository;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryUserRepository implements UserRepository {
    private final Map<Integer, User> users = new HashMap<>();
    private int lastId;

    @Override public int nextId() { return ++lastId; }

    @Override public void save(User user) { users.put(user.id(), user); }

    @Override public Optional<User> findByUsername(Username username) {
        return users.values().stream().filter(u -> u.username().equals(username)).findFirst();
    }
}
