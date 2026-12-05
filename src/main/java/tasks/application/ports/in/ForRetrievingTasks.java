package tasks.application.ports.in;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import tasks.domain.Task;

public interface ForRetrievingTasks {
    Optional<Task> findById(UUID id);
    List<Task> findAll();
}
