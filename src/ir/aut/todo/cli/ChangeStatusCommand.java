package ir.aut.todo.cli;

import ir.aut.todo.service.TaskService;

public class ChangeStatusCommand implements Command {
    private final TaskService tasks;

    public ChangeStatusCommand(TaskService tasks) {
        this.tasks = tasks;
    }

    @Override public String label() {
        return "Change task status";
    }

    @Override public void execute(ConsoleIO io) {
        int taskId = io.askId("Task ID");
        tasks.checkTask(taskId);
        tasks.changeStatus(taskId, io.ask("New status (done/pending)"));
        io.print("Task status updated");
    }
}
