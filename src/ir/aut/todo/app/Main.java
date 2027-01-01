package ir.aut.todo.app;

import ir.aut.todo.service.TodoService;
import ir.aut.todo.ui.ConsoleUI;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;

public class Main {
    public static void main(String[] args) {
        run(new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)),
                System.out, Clock.systemDefaultZone());
    }

    public static void run(BufferedReader in, PrintStream out, Clock clock) {
        new ConsoleUI(new TodoService(clock), in, out).run();
    }
}
