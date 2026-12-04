package tasks.adapters.in.cli;

import java.io.PrintStream;
import java.util.UUID;

import tasks.application.exceptions.TaskNotFound;
import tasks.application.ports.in.ForCreatingTasks;
import tasks.application.ports.in.ForRemovingTasks;
import tasks.application.ports.in.ForRetrievingTasks;
import tasks.domain.Task;

public final class TaskCli {
    private static final String USAGE = """
            Usage:
                tasks create <title> [description]      Creates a new task
                tasks list                              Lists all tasks created
                tasks get <id>                          Get a task by ID
                tasks delete <id>                       Delete a task by ID
                tasks [help, -h, --help]                Show this help
            """;

    private final ForCreatingTasks createTasks;
    private final ForRetrievingTasks retrieveTasks;
    private final ForRemovingTasks deleteTasks;
    private final PrintStream err;
    private final PrintStream out;

    public TaskCli(ForCreatingTasks createTask,
            ForRetrievingTasks retrieveTasks, ForRemovingTasks deleteTasks, PrintStream out, PrintStream err) {
        this.createTasks = createTask;
        this.retrieveTasks = retrieveTasks;
        this.deleteTasks = deleteTasks;
        this.out = out;
        this.err = err;
    }

    public int run(String[] args) {
        if (args.length == 0) {
            printUsage();
            return ErrorCodes.INPUT_ERROR.getCode();
        }

        try {
            return switch (args[0]) {
                case "create" -> create(args);
                case "list" -> list();
                case "get" -> {
                    if (args.length < 2) {
                        err.println("get requires an id");
                        yield ErrorCodes.INPUT_ERROR.getCode();
                    }
                    yield get(args[1]);
                }
                case "delete" -> {
                    if (args.length < 2) {
                        err.println("delete requires an id");
                        yield ErrorCodes.INPUT_ERROR.getCode();
                    }
                    yield delete(args[1]);
                }
                case "help", "-h", "--help" -> {
                    printUsage();
                    yield 0;
                }
                default -> {
                    err.println("Unknown command: " + args[0]);
                    printUsage();
                    yield ErrorCodes.INPUT_ERROR.getCode();
                }
            };
        } catch (IllegalArgumentException e) {
            err.println("Error: " + e.getMessage());
            return ErrorCodes.DOMAIN_ERROR.getCode();
        } catch (TaskNotFound e) {
            err.println(e.getMessage());
            return ErrorCodes.INPUT_ERROR.getCode();
        }
    }

    private int delete(String id) {
        deleteTasks.deleteById(UUID.fromString(id));
        return 0;
    }

    private int get(String id) {
        var task = retrieveTasks.findById(UUID.fromString(id));
        if (task.isPresent()) {
            out.println(format(task.get()));
        } else {
            out.println("Task not found.");
        }
        return 0;
    }

    private int list() {
        var tasks = retrieveTasks.findAll();
        if (tasks.isEmpty()) {
            out.println("No tasks.");
            return 0;
        }
        for (Task task : tasks) {
            out.println(format(task));
        }
        return 0;
    }

    private int create(String[] args) {
        if (args.length < 2) {
            err.println("create requires a title");
            return ErrorCodes.INPUT_ERROR.getCode();
        }
        var description = args.length > 2 ? args[2] : null;
        var task = createTasks.createTask(args[1], description);
        out.println(format(task));
        return 0;
    }

    private void printUsage() {
        out.println(USAGE);
    }

    private String format(Task task) {
        return "%s | %s | %s".formatted(
                task.getId(), task.getTitle(),
                task.getDescription() == null ? "" : task.getDescription());
    }

    private enum ErrorCodes {
        INPUT_ERROR(1),
        DOMAIN_ERROR(2);

        private final int code;

        ErrorCodes(int code) {
            this.code = code;
        }

        public int getCode() {
            return code;
        }
    }
}
