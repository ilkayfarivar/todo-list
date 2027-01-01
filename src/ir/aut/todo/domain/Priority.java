package ir.aut.todo.domain;

import java.util.Locale;

public enum Priority {
    LOW, MEDIUM, HIGH;

    public static Priority parse(String raw) {
        try {
            return valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new DomainException("Priority must be low, medium or high");
        }
    }

    public String label() {
        return name().toLowerCase(Locale.ROOT);
    }
}
