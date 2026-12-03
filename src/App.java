import tasks.adapters.in.cli.TaskCli;
import tasks.adapters.out.persistence.InMemoryTaskRepository;
import tasks.adapters.out.persistence.SqliteTaskRepository;
import tasks.application.ports.out.ForFindingTasks;
import tasks.application.ports.out.ForSavingTasks;
import tasks.application.usecases.CreateTaskUseCase;
import tasks.application.usecases.ReadingTasksUseCase;

public class App {
    public static void main(String[] args) throws Exception {
        var storage = System.getenv().getOrDefault("TASKS_STORAGE", "sqlite");
        int exitCode;

        if ("memory".equalsIgnoreCase(storage)) {
            var repository = new InMemoryTaskRepository();
            exitCode = run(args, repository, repository);
        } else {
            var dbPath = System.getenv().getOrDefault("TASKS_DB", "tasks.db");
            try (var repository = new SqliteTaskRepository("jdbc:sqlite:" + dbPath)) {
                exitCode = run(args, repository, repository);
            }
        }
        System.exit(exitCode);
    }

    private static int run(String[] args,
            ForSavingTasks saving,
            ForFindingTasks finding) {
        var creatingTaskUseCase = new CreateTaskUseCase(saving);
        var readingTasksUseCase = new ReadingTasksUseCase(finding);
        var cli = new TaskCli(
                creatingTaskUseCase, readingTasksUseCase, System.out, System.err);
        return cli.run(args);
    }
}
