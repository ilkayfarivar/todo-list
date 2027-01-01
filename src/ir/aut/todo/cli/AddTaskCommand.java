package ir.aut.todo.cli;

import ir.aut.todo.service.TaskService;

public class AddTaskCommand implements Command {
    private final TaskService tasks;

    public AddTaskCommand(TaskService tasks) {
        this.tasks = tasks;
    }

    @Override public String label() {
        return "Add task";
    }

    @Override public void execute(ConsoleIO io) {
        int listId = io.askId("List ID");
        tasks.checkList(listId);
        String title = io.ask("Title");
        String priority = io.ask("Priority (low/medium/high)");
        String deadline = io.ask("Deadline (YYYY-MM-DD, blank = none)");
        int id = tasks.add(listId, title, priority, deadline);
        io.print("Task added (ID " + id + ")");
    }
}
