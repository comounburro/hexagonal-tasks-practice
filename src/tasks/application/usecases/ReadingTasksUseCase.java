package tasks.application.usecases;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import tasks.application.ports.in.ForRetrievingTasks;
import tasks.application.ports.out.ForFindingTasks;
import tasks.domain.Task;

public class ReadingTasksUseCase implements ForRetrievingTasks {
    private final ForFindingTasks tasks;
    
    public ReadingTasksUseCase(ForFindingTasks tasks) {
        this.tasks = tasks;
    }

    @Override
    public Optional<Task> findById(UUID id) {
        return tasks.findById(id);
    }

    @Override
    public List<Task> findAll() {
        return tasks.findAll();
    }
    
}
