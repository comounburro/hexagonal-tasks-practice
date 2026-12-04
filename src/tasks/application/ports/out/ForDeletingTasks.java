package tasks.application.ports.out;

import java.util.UUID;

public interface ForDeletingTasks {
    boolean deleteById(UUID id);
}
