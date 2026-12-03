package tasks.domain;

import java.util.Objects;
import java.util.UUID;

public final class Task {
    private static final int MAX_DESCRIPTION_LENGTH = 2000;
    private final UUID id;
    private String title;
    private String description;

    private Task(UUID id, String title, String description) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.title = validateTitle(title);
        this.description = validateDescription(description);
    }

    // #region Builders
    public static Task createTask(String title, String description) {
        var taskId = UUID.randomUUID();
        return new Task(taskId, title, description);
    }

    public static Task reconstitute(UUID id, String title, String description) {
        return new Task(id, title, description);
    }
    // #endregion

    // #region Domain methods
    public void rename(String renamedTitle) {
        this.title = validateTitle(renamedTitle);
    }

    public void changeDescription(String newDescription) {
        this.description = validateDescription(newDescription);
    }
    // #endregion

    // #region Getters
    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }
    // #endregion

    private static String validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("a non blank title should be provided");
        }
        return title;
    }

    private static String validateDescription(String description) {
        if (description != null && description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException(
                    "Description length should not exceed " + MAX_DESCRIPTION_LENGTH + " characters.");
        }
        return description;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Task other && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    // @Override
    // public String toString() {

    // }
}