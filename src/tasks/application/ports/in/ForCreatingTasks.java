package tasks.application.ports.in;

import tasks.domain.Task;

public interface ForCreatingTasks {
    Task createTask(String title, String description);
}
