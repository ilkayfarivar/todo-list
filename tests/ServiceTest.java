import ir.aut.todo.domain.DomainException;
import ir.aut.todo.domain.Task;
import ir.aut.todo.repository.DataAccessException;
import ir.aut.todo.repository.TaskRepository;
import ir.aut.todo.repository.memory.InMemoryTaskListRepository;
import ir.aut.todo.repository.memory.InMemoryTaskRepository;
import ir.aut.todo.repository.memory.InMemoryUserRepository;
import ir.aut.todo.service.AccessGuard;
import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.Pbkdf2PasswordHasher;
import ir.aut.todo.service.Session;
import ir.aut.todo.service.TaskListService;
import ir.aut.todo.service.TaskService;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

/** Dependency-free checks of the service layer, including repository failures. */
public class ServiceTest {
    /** A repository that can be told to fail on writes. */
    static final class FailingTaskRepository implements TaskRepository {
        private final TaskRepository real = new InMemoryTaskRepository();
        boolean failWrites;

        @Override public int nextId() { return real.nextId(); }
        @Override public void save(Task task) { failIfAsked(); real.save(task); }
        @Override public Optional<Task> findById(int id) { return real.findById(id); }
        @Override public List<Task> findByList(int listId) { return real.findByList(listId); }
        @Override public void deleteById(int id) { failIfAsked(); real.deleteById(id); }

        private void failIfAsked() {
            if (failWrites) throw new DataAccessException("write failed", null);
        }
    }

    public static void main(String[] args) {
        Clock clock = Clock.fixed(Instant.parse("2027-01-01T00:00:00Z"), ZoneOffset.UTC);
        var listRepo = new InMemoryTaskListRepository();
        var taskRepo = new FailingTaskRepository();
        var session = new Session();
        var guard = new AccessGuard(listRepo, taskRepo, session);
        var auth = new AuthService(new InMemoryUserRepository(), new Pbkdf2PasswordHasher(), session);
        var lists = new TaskListService(listRepo, taskRepo, guard, session);
        var tasks = new TaskService(taskRepo, guard, clock);

        expect("guest is rejected", "Please log in first", lists::summaries);

        auth.register("ali", "password123");
        auth.login("ali", "password123");
        int list = lists.create("Home");
        int task = tasks.add(list, "Old", "low", "");

        expect("invalid edit is rejected", "Priority must be low, medium or high",
                () -> tasks.edit(task, "New", "urgent", ""));
        check("rejected edit changes nothing", tasks.tasksOf(list).get(0).title().value().equals("Old"));

        taskRepo.failWrites = true;
        boolean failed = false;
        try {
            tasks.changeStatus(task, "done");
        } catch (DataAccessException e) {
            failed = true;
        }
        check("write failure is reported", failed);
        check("failed write changes nothing", tasks.tasksOf(list).get(0).isPending());
        taskRepo.failWrites = false;

        auth.logout();
        auth.register("sara", "password123");
        auth.login("sara", "password123");
        expect("other user's task is hidden", "Item not found", () -> tasks.delete(task));
        expect("other user's list is hidden", "Item not found", () -> tasks.tasksOf(list));
        System.out.println("All service tests passed");
    }

    private static void expect(String name, String message, Runnable action) {
        try {
            action.run();
        } catch (DomainException e) {
            check(name, e.getMessage().equals(message));
            return;
        }
        check(name, false);
    }

    private static void check(String name, boolean ok) {
        if (!ok) throw new AssertionError(name);
        System.out.println("PASS " + name);
    }
}
