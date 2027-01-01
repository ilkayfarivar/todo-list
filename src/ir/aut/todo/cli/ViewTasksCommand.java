package ir.aut.todo.cli;

import ir.aut.todo.service.TaskService;

public class ViewTasksCommand implements Command {
    private final TaskService tasks;

    public ViewTasksCommand(TaskService tasks) {
        this.tasks = tasks;
    }

    @Override public String label() {
        return "View tasks of a list";
    }

    @Override public void execute(ConsoleIO io) {
        var found = tasks.tasksOf(io.askId("List ID"));
        if (found.isEmpty()) io.print("This list has no tasks");
        for (var task : found) {
            io.print(TaskFormatter.format(task) + " | " + task.status().label());
        }
    }
}
