package ir.aut.todo.domain;

/** Salted password hash. Arrays are copied so the value stays immutable. */
public record PasswordHash(byte[] salt, byte[] hash) {
    public PasswordHash {
        salt = salt.clone();
        hash = hash.clone();
    }

    @Override public byte[] salt() { return salt.clone(); }

    @Override public byte[] hash() { return hash.clone(); }
}
