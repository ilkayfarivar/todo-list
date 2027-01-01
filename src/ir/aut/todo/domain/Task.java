package ir.aut.todo.domain;

import java.time.LocalDate;
import java.util.Optional;

/** Immutable: every change returns a new Task that must be saved explicitly. */
public record Task(int id, int listId, TaskTitle title, Priority priority,
                   Optional<Deadline> deadline, TaskStatus status) {

    public boolean isPending() {
        return status == TaskStatus.PENDING;
    }

    public boolean isOverdue(LocalDate today) {
        return isPending() && deadline.map(d -> d.isBefore(today)).orElse(false);
    }

    public void ensureEditable() {
        if (!isPending()) throw new DomainException("Only pending tasks can be edited");
    }

    public Task edit(TaskTitle newTitle, Priority newPriority, Optional<Deadline> newDeadline) {
        ensureEditable();
        return new Task(id, listId, newTitle, newPriority, newDeadline, status);
    }

    public Task changeStatus(TaskStatus newStatus) {
        if (status == newStatus) {
            throw new DomainException("The task is already " + newStatus.label());
        }
        return new Task(id, listId, title, priority, deadline, newStatus);
    }
}
