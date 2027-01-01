package ir.aut.todo.model;

public class User {
    public final int id;
    public final String username;
    public final byte[] salt;
    public final byte[] passwordHash;

    public User(int id, String username, byte[] salt, byte[] passwordHash) {
        this.id = id;
        this.username = username;
        this.salt = salt;
        this.passwordHash = passwordHash;
    }
}
