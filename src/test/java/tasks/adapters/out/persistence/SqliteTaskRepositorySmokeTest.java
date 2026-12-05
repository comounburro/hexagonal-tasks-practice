package tasks.adapters.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import tasks.domain.Task;

public final class SqliteTaskRepositorySmokeTest {

    @Test
    void savesFindsUpdatesAndDeletesTasks() {
        try (var repository = new SqliteTaskRepository("jdbc:sqlite::memory:")) {
            var task = Task.createTask("Buy milk", "2% milk");
            repository.save(task);

            assertTrue(repository.findById(task.getId()).isPresent(), "saved task is found");
            assertTrue(repository.findById(UUID.randomUUID()).isEmpty(), "unknown id is empty");
            assertEquals(1, repository.findAll().size(), "one task is listed");

            var updated = Task.reconstitute(task.getId(), "Buy oat milk", null);
            repository.save(updated);

            var reloaded = repository.findById(task.getId()).orElseThrow();
            assertEquals("Buy oat milk", reloaded.getTitle(), "upsert updates the title");
            assertNull(reloaded.getDescription(), "null description round-trips");
            assertEquals(1, repository.findAll().size(), "upsert does not duplicate the task");

            assertTrue(repository.deleteById(task.getId()), "existing task gets deleted");
            assertFalse(repository.deleteById(task.getId()), "second delete reports nothing deleted");
            assertTrue(repository.findById(task.getId()).isEmpty(), "task is gone after deletion");
        }
    }
}
