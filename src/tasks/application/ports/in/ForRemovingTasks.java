package tasks.application.ports.in;

import java.util.UUID;

public interface ForRemovingTasks {
    void deleteById(UUID id);
}
