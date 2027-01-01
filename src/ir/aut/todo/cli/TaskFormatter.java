package ir.aut.todo.cli;

import ir.aut.todo.domain.Task;

final class TaskFormatter {
    private TaskFormatter() { }

    static String format(Task task) {
        String deadline = task.deadline().map(d -> d.date().toString()).orElse("No deadline");
        return "#" + task.id() + " " + task.title().value() + " | " + task.priority().label()
                + " | " + deadline;
    }
}
