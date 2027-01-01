package ir.aut.todo.service;

import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.repository.TaskRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class OverdueService {
    private static final Comparator<OverdueTask> OLDEST_FIRST = Comparator
            .<OverdueTask, LocalDate>comparing(o -> o.task().deadline().orElseThrow().date())
            .thenComparingInt(o -> o.task().id());

    private final TaskListRepository lists;
    private final TaskRepository tasks;
    private final Session session;
    private final Clock clock;

    public OverdueService(TaskListRepository lists, TaskRepository tasks, Session session, Clock clock) {
        this.lists = lists;
        this.tasks = tasks;
        this.session = session;
        this.clock = clock;
    }

    public List<OverdueTask> overdueTasks() {
        int userId = session.requireUserId();
        LocalDate today = LocalDate.now(clock);
        return lists.findByOwner(userId).stream()
                .flatMap(list -> tasks.findByList(list.id()).stream()
                        .filter(task -> task.isOverdue(today))
                        .map(task -> new OverdueTask(list.name().value(), task)))
                .sorted(OLDEST_FIRST)
                .toList();
    }
}
