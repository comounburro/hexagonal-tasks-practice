package tasks.application.usecases;

import java.util.UUID;

import tasks.application.exceptions.TaskNotFound;
import tasks.application.ports.in.ForRemovingTasks;
import tasks.application.ports.out.ForDeletingTasks;

public class DeleteTasksUseCase implements ForRemovingTasks {
    private final ForDeletingTasks repository;

    public DeleteTasksUseCase(ForDeletingTasks repository) {
        this.repository = repository;
    }

    @Override
    public void deleteById(UUID id) {
        if (!this.repository.deleteById(id)) {
            throw new TaskNotFound(id);
        }
    }
}
