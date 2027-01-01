package ir.aut.todo.cli;

import ir.aut.todo.service.AuthService;

public class LogoutCommand implements Command {
    private final AuthService auth;

    public LogoutCommand(AuthService auth) {
        this.auth = auth;
    }

    @Override public String label() {
        return "Log out";
    }

    @Override public void execute(ConsoleIO io) {
        auth.logout();
        io.print("Logged out");
    }
}
