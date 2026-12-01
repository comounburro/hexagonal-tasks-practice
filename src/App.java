import tasks.adapters.in.cli.TaskCli;
import tasks.adapters.out.persistence.InMemoryTaskRepository;
import tasks.application.usecases.CreateTaskUseCase;
import tasks.application.usecases.ReadingTasksUseCase;

public class App {
    public static void main(String[] args) throws Exception {
        var repository = new InMemoryTaskRepository();
        var creatingTaskUseCase = new CreateTaskUseCase(repository);
        var readingTasksUseCase = new ReadingTasksUseCase(repository);
        var cli = new TaskCli(creatingTaskUseCase, readingTasksUseCase, System.out, System.err);
        System.exit(cli.run(args));
    }
}
