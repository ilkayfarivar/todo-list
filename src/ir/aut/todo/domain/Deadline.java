package ir.aut.todo.domain;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public record Deadline(LocalDate date) {
    /** Parses a new deadline entered by the user; it must not be before today. */
    public static Deadline parseNew(String raw, LocalDate today) {
        LocalDate date;
        try {
            date = LocalDate.parse(raw.trim());
        } catch (DateTimeParseException e) {
            throw new DomainException("Invalid date: use YYYY-MM-DD");
        }
        if (date.isBefore(today)) throw new DomainException("Deadline cannot be in the past");
        return new Deadline(date);
    }

    public boolean isBefore(LocalDate day) {
        return date.isBefore(day);
    }
}
