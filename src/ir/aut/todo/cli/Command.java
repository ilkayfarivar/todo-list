package ir.aut.todo.cli;

/** One menu entry. New features are added as new commands without changing the menu loop. */
public interface Command {
    String label();

    void execute(ConsoleIO io);
}
