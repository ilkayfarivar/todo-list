package ir.aut.todo.cli;

import ir.aut.todo.service.TaskService;

public class EditTaskCommand implements Command {
    private final TaskService tasks;

    public EditTaskCommand(TaskService tasks) {
        this.tasks = tasks;
    }

    @Override public String label() {
        return "Edit task";
    }

    @Override public void execute(ConsoleIO io) {
        int taskId = io.askId("Task ID");
        tasks.checkEditable(taskId);
        String title = io.ask("New title (blank = keep)");
        String priority = io.ask("New priority (blank = keep)");
        String deadline = io.ask("New deadline (YYYY-MM-DD, blank = keep, - = remove)");
        tasks.edit(taskId, title, priority, deadline);
        io.print("Task updated");
    }
}
