package ir.aut.todo.domain;

import java.util.Locale;

public enum TaskStatus {
    PENDING, DONE;

    public static TaskStatus parse(String raw) {
        try {
            return valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new DomainException("Status must be done or pending");
        }
    }

    public String label() {
        return name().toLowerCase(Locale.ROOT);
    }
}
