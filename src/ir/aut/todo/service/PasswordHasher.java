package ir.aut.todo.service;

import ir.aut.todo.domain.PasswordHash;

public interface PasswordHasher {
    PasswordHash hash(String password);

    boolean matches(String password, PasswordHash expected);
}
