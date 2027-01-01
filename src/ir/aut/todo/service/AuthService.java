package ir.aut.todo.service;

import ir.aut.todo.domain.DomainException;
import ir.aut.todo.domain.User;
import ir.aut.todo.domain.Username;
import ir.aut.todo.repository.UserRepository;

public class AuthService {
    private static final int MIN_PASSWORD_LENGTH = 8;
    private final UserRepository users;
    private final PasswordHasher hasher;
    private final Session session;

    public AuthService(UserRepository users, PasswordHasher hasher, Session session) {
        this.users = users;
        this.hasher = hasher;
        this.session = session;
    }

    public void register(String rawUsername, String password) {
        Username username = new Username(rawUsername);
        if (password.isEmpty()) throw new DomainException("Password is required");
        if (password.codePointCount(0, password.length()) < MIN_PASSWORD_LENGTH) {
            throw new DomainException("Password must be at least 8 characters");
        }
        if (users.findByUsername(username).isPresent()) {
            throw new DomainException("Username is already taken");
        }
        users.save(new User(users.nextId(), username, hasher.hash(password)));
    }

    public void login(String rawUsername, String password) {
        User user = (rawUsername.isBlank()
                ? java.util.Optional.<User>empty()
                : users.findByUsername(new Username(rawUsername)))
                .filter(u -> hasher.matches(password, u.passwordHash()))
                .orElseThrow(() -> new DomainException("Invalid username or password"));
        session.start(user);
    }

    public void logout() {
        session.requireUserId();
        session.end();
    }

    public boolean isLoggedIn() {
        return session.isLoggedIn();
    }
}
