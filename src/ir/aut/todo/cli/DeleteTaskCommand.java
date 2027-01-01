package ir.aut.todo.cli;

import ir.aut.todo.service.TaskService;

public class DeleteTaskCommand implements Command {
    private final TaskService tasks;

    public DeleteTaskCommand(TaskService tasks) {
        this.tasks = tasks;
    }

    @Override public String label() {
        return "Delete task";
    }

    @Override public void execute(ConsoleIO io) {
        int taskId = io.askId("Task ID");
        tasks.checkTask(taskId);
        if (io.ask("Delete this task? (y/n)").trim().equalsIgnoreCase("y")) {
            tasks.delete(taskId);
            io.print("Task deleted");
        } else {
            io.print("Deletion cancelled");
        }
    }
}
