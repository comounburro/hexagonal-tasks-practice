package tasks.adapters.out.persistence.exceptions;

public class TaskPersistenceException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public TaskPersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
