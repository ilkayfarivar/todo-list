package ir.aut.todo.service;

import ir.aut.todo.domain.DomainException;
import ir.aut.todo.domain.User;
import java.util.Optional;

/** Holds the logged-in user. Every protected operation asks it for the user ID. */
public class Session {
    private User currentUser;

    public boolean isLoggedIn() { return currentUser != null; }

    public int requireUserId() {
        return Optional.ofNullable(currentUser)
                .orElseThrow(() -> new DomainException("Please log in first"))
                .id();
    }

    void start(User user) { currentUser = user; }

    void end() { currentUser = null; }
}
