package tasks.application.ports.out;

import tasks.domain.Task;

public interface ForSavingTasks {
    Task save(Task task);
}
