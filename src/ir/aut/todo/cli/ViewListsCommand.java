package ir.aut.todo.cli;

import ir.aut.todo.service.TaskListService;

public class ViewListsCommand implements Command {
    private final TaskListService lists;

    public ViewListsCommand(TaskListService lists) {
        this.lists = lists;
    }

    @Override public String label() {
        return "View lists";
    }

    @Override public void execute(ConsoleIO io) {
        var summaries = lists.summaries();
        if (summaries.isEmpty()) io.print("You have no lists yet");
        for (var s : summaries) {
            io.print("#" + s.id() + " " + s.name() + " | pending: " + s.pendingCount());
        }
    }
}
