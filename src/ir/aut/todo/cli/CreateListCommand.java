package ir.aut.todo.cli;

import ir.aut.todo.service.TaskListService;

public class CreateListCommand implements Command {
    private final TaskListService lists;

    public CreateListCommand(TaskListService lists) {
        this.lists = lists;
    }

    @Override public String label() {
        return "Create list";
    }

    @Override public void execute(ConsoleIO io) {
        int id = lists.create(io.ask("List name"));
        io.print("List created (ID " + id + ")");
    }
}
