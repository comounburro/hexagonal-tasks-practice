package tasks.application.exceptions;

import java.util.UUID;

public class TaskNotFound extends RuntimeException {
    public TaskNotFound(UUID id) {
        super("Task not found with id: " + id.toString());
    }
}
