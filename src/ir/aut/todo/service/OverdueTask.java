package ir.aut.todo.service;

import ir.aut.todo.domain.Task;

public record OverdueTask(String listName, Task task) { }
