package tasks.adapters.out.persistence;

import java.util.UUID;

import tasks.domain.Task;

public final class SqliteTaskRepositorySmokeTest {

    public static void main(String[] args) {
        try (var repository = new SqliteTaskRepository("jdbc:sqlite::memory:")) {
            var task = Task.createTask("Buy milk", "2% milk");
            repository.save(task);

            check(repository.findById(task.getId()).isPresent(), "saved task is found");
            check(repository.findById(UUID.randomUUID()).isEmpty(), "unknown id is empty");
            check(repository.findAll().size() == 1, "one task is listed");

            var updated = Task.reconstitute(task.getId(), "Buy oat milk", null);
            repository.save(updated);

            var reloaded = repository.findById(task.getId()).orElseThrow();
            check(reloaded.getTitle().equals("Buy oat milk"), "upsert updates the title");
            check(reloaded.getDescription() == null, "null description round-trips");
            check(repository.findAll().size() == 1, "upsert does not duplicate the task");

            check(repository.deleteById(task.getId()), "existing task get's deleted");
            check(!repository.deleteById(task.getId()), "second delete reports nothing deleted");
            check(repository.findById(task.getId()).isEmpty(), "task is gone after deletion");
        }

        System.out.println("SqliteTaskRepository smoke test passed");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
