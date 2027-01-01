package ir.aut.todo.repository;

/** The data store could not be read or written. Never used to mean "no result". */
public class DataAccessException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
