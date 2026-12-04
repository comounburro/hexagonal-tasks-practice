import tasks.adapters.in.cli.TaskCli;
import tasks.adapters.out.persistence.InMemoryTaskRepository;
import tasks.adapters.out.persistence.SqliteTaskRepository;
import tasks.adapters.out.persistence.exceptions.TaskPersistenceException;
import tasks.application.ports.out.ForDeletingTasks;
import tasks.application.ports.out.ForFindingTasks;
import tasks.application.ports.out.ForSavingTasks;
import tasks.application.usecases.CreateTaskUseCase;
import tasks.application.usecases.DeleteTasksUseCase;
import tasks.application.usecases.ReadingTasksUseCase;

public class App {
    private static final int STORAGE_ERROR = 3;

    public static void main(String[] args) {
        var storage = System.getenv().getOrDefault("TASKS_STORAGE", "sqlite");

        if (!storage.equalsIgnoreCase("sqlite") && !storage.equalsIgnoreCase("memory")) {
            System.err.println("Unknown TASKS_STORAGE: " + storage
                    + " (expected sqlite or memory)");
            System.exit(1);
            return;
        }

        int exitCode;
        try {
            if ("memory".equalsIgnoreCase(storage)) {
                var repository = new InMemoryTaskRepository();
                exitCode = run(args, repository, repository, repository);
            } else {
                var dbPath = System.getenv().getOrDefault("TASKS_DB", "tasks.db");
                if (dbPath.isBlank()) {
                    dbPath = "tasks.db";
                }
                try (var repository = new SqliteTaskRepository("jdbc:sqlite:" + dbPath)) {
                    exitCode = run(args, repository, repository, repository);
                }
            }
        } catch (TaskPersistenceException e) {
            System.err.println("Storage error: " + e.getMessage());
            exitCode = STORAGE_ERROR;
        }

        System.exit(exitCode);
    }

    private static int run(String[] args,
            ForSavingTasks saving,
            ForFindingTasks finding, ForDeletingTasks deleting) {
        var creatingTaskUseCase = new CreateTaskUseCase(saving);
        var readingTasksUseCase = new ReadingTasksUseCase(finding);
        var deletingTasksUseCase = new DeleteTasksUseCase(deleting);
        var cli = new TaskCli(
                creatingTaskUseCase, readingTasksUseCase, deletingTasksUseCase, System.out, System.err);
        return cli.run(args);
    }
}
