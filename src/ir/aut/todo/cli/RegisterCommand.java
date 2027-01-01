package ir.aut.todo.cli;

import ir.aut.todo.service.AuthService;

public class RegisterCommand implements Command {
    private final AuthService auth;

    public RegisterCommand(AuthService auth) {
        this.auth = auth;
    }

    @Override public String label() {
        return "Register";
    }

    @Override public void execute(ConsoleIO io) {
        String username = io.ask("Username");
        String password = io.ask("Password");
        auth.register(username, password);
        io.print("Registration successful");
    }
}
