package ir.aut.todo.domain;

public record TaskTitle(String value) {
    public TaskTitle {
        value = TextRules.trimmedWithin(value, 80, "Task title must be 1 to 80 characters");
    }
}
