package ir.aut.todo.cli;

import ir.aut.todo.service.TaskListService;

public class DeleteListCommand implements Command {
    private final TaskListService lists;

    public DeleteListCommand(TaskListService lists) {
        this.lists = lists;
    }

    @Override public String label() {
        return "Delete list";
    }

    @Override public void execute(ConsoleIO io) {
        lists.delete(io.askId("List ID"));
        io.print("List deleted");
    }
}
