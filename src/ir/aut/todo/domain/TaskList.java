package ir.aut.todo.domain;

public record TaskList(int id, int ownerId, ListName name) {
    public boolean isOwnedBy(int userId) {
        return ownerId == userId;
    }
}
