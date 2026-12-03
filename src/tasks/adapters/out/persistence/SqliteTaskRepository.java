package tasks.adapters.out.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import tasks.application.ports.out.ForFindingTasks;
import tasks.application.ports.out.ForSavingTasks;
import tasks.domain.Task;
import tasks.adapters.out.persistence.exceptions.TaskPersistenceException;

public final class SqliteTaskRepository implements ForFindingTasks, ForSavingTasks, AutoCloseable {

  private static final String CREATE_TABLE = """
      CREATE TABLE IF NOT EXISTS tasks (
          id          TEXT PRIMARY KEY,
          title       TEXT NOT NULL,
          description TEXT
      )
      """;

  private static final String FIND_BY_ID = """
      SELECT id, title, description FROM tasks WHERE id = ?
      """;

  private static final String FIND_ALL = """
      SELECT id, title, description FROM tasks ORDER BY rowid
      """;

  private static final String UPSERT_TASK = """
        INSERT INTO tasks (id, title, description)
        VALUES (?, ?, ?)
        ON CONFLICT(id) DO UPDATE SET
          title = excluded.title,
          description = excluded.description
      """;

  private final Connection connection;

  public SqliteTaskRepository(String jdbcUrl) {
    this.connection = openConnection(jdbcUrl);
  }

  @Override
  public Task save(Task task) {
    try {
      try (var statement = connection.prepareStatement(UPSERT_TASK)) {
        statement.setString(1, task.getId().toString());
        statement.setString(2, task.getTitle());
        statement.setString(3, task.getDescription());
        statement.executeUpdate();
        return task;
      }
    } catch (SQLException e) {
      throw new TaskPersistenceException("Could not save task", e);
    }
  }

  @Override
  public Optional<Task> findById(UUID id) {
    try {
      try (var statement = connection.prepareStatement(FIND_BY_ID)) {
        statement.setString(1, id.toString());
        try (var results = statement.executeQuery()) {
          return results.next() ? Optional.of(mapRow(results)) : Optional.empty();
        }
      }
    } catch (SQLException e) {
      throw new TaskPersistenceException("Could not find task with id: " + id, e);
    }
  }

  @Override
  public List<Task> findAll() {
    try {
      try (var statement = connection.prepareStatement(FIND_ALL)) {
        List<Task> tasks = new ArrayList<>();
        var results = statement.executeQuery();
        while (results.next()) {
          tasks.add(mapRow(results));
        }
        return List.copyOf(tasks);
      }
    } catch (SQLException e) {
      throw new TaskPersistenceException("Could not find all tasks", e);
    }
  }

  private static Connection openConnection(String jdbcUrl) {
    Connection connection = null;
    try {
      connection = DriverManager.getConnection(jdbcUrl);
      try (var statement = connection.createStatement()) {
        statement.execute(CREATE_TABLE);
      }
    } catch (SQLException e) {
      throw new TaskPersistenceException("Could not establish connection to database", e);
    }
    return connection;
  }

  private static Task mapRow(ResultSet results) throws SQLException {
    return Task.reconstitute(UUID.fromString(results.getString("id")),
        results.getString("title"), results.getString("description"));
  }

  @Override
  public void close() throws Exception {
    closeQuitely(connection);
  }

  private static void closeQuitely(Connection connection) throws SQLException {
    if (connection == null) {
      return;
    }
    connection.close();
  }

}
