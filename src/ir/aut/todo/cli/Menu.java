package ir.aut.todo.cli;

import ir.aut.todo.domain.DomainException;
import ir.aut.todo.repository.DataAccessException;
import ir.aut.todo.service.AuthService;
import java.util.List;

public class Menu {
    private final ConsoleIO io;
    private final AuthService auth;
    private final List<Command> guestCommands;
    private final List<Command> userCommands;

    public Menu(ConsoleIO io, AuthService auth,
                List<Command> guestCommands, List<Command> userCommands) {
        this.io = io;
        this.auth = auth;
        this.guestCommands = List.copyOf(guestCommands);
        this.userCommands = List.copyOf(userCommands);
    }

    public void run() {
        while (!io.isClosed()) {
            List<Command> commands = auth.isLoggedIn() ? userCommands : guestCommands;
            print(commands);
            String choice = io.ask("Choice").trim();
            if (io.isClosed() || choice.equals("0")) break;
            execute(commands, choice);
        }
        io.print("Goodbye");
    }

    private void print(List<Command> commands) {
        io.print("");
        for (int i = 0; i < commands.size(); i++) {
            io.print((i + 1) + ") " + commands.get(i).label());
        }
        io.print("0) Exit");
    }

    private void execute(List<Command> commands, String choice) {
        for (int i = 0; i < commands.size(); i++) {
            if (choice.equals(String.valueOf(i + 1))) {
                try {
                    commands.get(i).execute(io);
                } catch (DomainException e) {
                    io.print(e.getMessage());
                } catch (DataAccessException e) {
                    io.print("Data access error: the operation was not completed");
                }
                return;
            }
        }
        io.print("Invalid option");
    }
}
