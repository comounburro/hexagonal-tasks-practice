package tasks.application.ports.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import tasks.domain.Task;

public interface ForFindingTasks {
    Optional<Task> findById(UUID id);
    List<Task> findAll();
}
