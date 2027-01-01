package ir.aut.todo.cli;

import ir.aut.todo.service.OverdueService;

public class ViewOverdueCommand implements Command {
    private final OverdueService overdue;

    public ViewOverdueCommand(OverdueService overdue) {
        this.overdue = overdue;
    }

    @Override public String label() {
        return "View overdue tasks";
    }

    @Override public void execute(ConsoleIO io) {
        var found = overdue.overdueTasks();
        if (found.isEmpty()) io.print("No overdue tasks");
        for (var item : found) {
            io.print("[" + item.listName() + "] " + TaskFormatter.format(item.task()));
        }
    }
}
