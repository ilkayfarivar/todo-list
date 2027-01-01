package ir.aut.todo.cli;

import ir.aut.todo.service.AuthService;

public class LoginCommand implements Command {
    private final AuthService auth;

    public LoginCommand(AuthService auth) {
        this.auth = auth;
    }

    @Override public String label() {
        return "Log in";
    }

    @Override public void execute(ConsoleIO io) {
        String username = io.ask("Username");
        String password = io.ask("Password");
        auth.login(username, password);
        io.print("Login successful");
    }
}
