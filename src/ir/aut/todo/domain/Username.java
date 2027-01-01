package ir.aut.todo.domain;

public record Username(String value) {
    public Username {
        value = value.trim();
        if (value.isEmpty()) throw new DomainException("Username is required");
    }
}
