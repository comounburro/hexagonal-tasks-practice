package tasks.adapters.out.persistence;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import tasks.application.ports.out.ForDeletingTasks;
import tasks.application.ports.out.ForFindingTasks;
import tasks.application.ports.out.ForSavingTasks;
import tasks.domain.Task;

public class InMemoryTaskRepository implements ForSavingTasks, ForFindingTasks, ForDeletingTasks {

    private final Map<UUID, Task> tasks = new ConcurrentHashMap<>();

    @Override
    public Task save(Task task) {
        tasks.put(task.getId(), task);
        return task;
    }

    @Override
    public Optional<Task> findById(UUID id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public List<Task> findAll() {
        return List.copyOf(tasks.values());
    }

    @Override
    public boolean deleteById(UUID id) {
        return tasks.remove(id) != null;
    }
}
