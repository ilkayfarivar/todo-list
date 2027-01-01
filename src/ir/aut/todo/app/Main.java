package ir.aut.todo.app;

import ir.aut.todo.cli.*;
import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.repository.TaskRepository;
import ir.aut.todo.repository.memory.InMemoryTaskListRepository;
import ir.aut.todo.repository.memory.InMemoryTaskRepository;
import ir.aut.todo.repository.memory.InMemoryUserRepository;
import ir.aut.todo.service.AccessGuard;
import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.OverdueService;
import ir.aut.todo.service.Pbkdf2PasswordHasher;
import ir.aut.todo.service.Session;
import ir.aut.todo.service.TaskListService;
import ir.aut.todo.service.TaskService;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.List;

/** Composition root: the only place that knows the concrete implementations. */
public class Main {
    public static void main(String[] args) {
        run(new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)),
                System.out, Clock.systemDefaultZone());
    }

    public static void run(BufferedReader in, PrintStream out, Clock clock) {
        TaskListRepository listRepository = new InMemoryTaskListRepository();
        TaskRepository taskRepository = new InMemoryTaskRepository();
        Session session = new Session();
        AccessGuard guard = new AccessGuard(listRepository, taskRepository, session);

        AuthService auth = new AuthService(new InMemoryUserRepository(),
                new Pbkdf2PasswordHasher(), session);
        TaskListService lists = new TaskListService(listRepository, taskRepository, guard, session);
        TaskService tasks = new TaskService(taskRepository, guard, clock);
        OverdueService overdue = new OverdueService(listRepository, taskRepository, session, clock);

        List<Command> guestCommands = List.of(new RegisterCommand(auth), new LoginCommand(auth));
        List<Command> userCommands = List.of(
                new CreateListCommand(lists), new ViewListsCommand(lists), new DeleteListCommand(lists),
                new AddTaskCommand(tasks), new ViewTasksCommand(tasks), new EditTaskCommand(tasks),
                new ChangeStatusCommand(tasks), new DeleteTaskCommand(tasks),
                new ViewOverdueCommand(overdue), new LogoutCommand(auth));

        new Menu(new ConsoleIO(in, out), auth, guestCommands, userCommands).run();
    }
}
