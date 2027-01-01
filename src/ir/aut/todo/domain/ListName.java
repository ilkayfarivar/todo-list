package ir.aut.todo.domain;

public record ListName(String value) {
    public ListName {
        value = TextRules.trimmedWithin(value, 40, "List name must be 1 to 40 characters");
    }
}
