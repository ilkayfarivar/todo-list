package ir.aut.todo.domain;

public record User(int id, Username username, PasswordHash passwordHash) { }
