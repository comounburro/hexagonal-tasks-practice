package tasks.application.usecases;

import tasks.application.ports.in.ForCreatingTasks;
import tasks.application.ports.out.ForSavingTasks;
import tasks.domain.Task;

public class CreateTaskUseCase implements ForCreatingTasks {
    private final ForSavingTasks tasks;

    public CreateTaskUseCase(ForSavingTasks tasks) {
        this.tasks = tasks;
    }

    @Override
    public Task createTask(String title, String description) {
        var task = Task.createTask(title, description);
        return tasks.save(task);
    }
}
