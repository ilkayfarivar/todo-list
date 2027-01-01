package ir.aut.todo.domain;

/** A business rule was violated. The message is safe to show to the user. */
public class DomainException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public DomainException(String message) {
        super(message);
    }
}
