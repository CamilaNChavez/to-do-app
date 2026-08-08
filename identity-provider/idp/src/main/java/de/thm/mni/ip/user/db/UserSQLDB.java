package de.thm.mni.ip.user.db;

import de.thm.mni.ip.user.model.User;
import io.vertx.core.Future;
import io.vertx.sqlclient.Pool;
import io.vertx.sqlclient.Row;
import io.vertx.sqlclient.Tuple;

import java.util.*;

/**
 * Mock implementation of UserDB for testing purposes.
 * This class simulates a user database using an in-memory map.
 */
public class UserSQLDB implements UserDB {

  // jdbc connection pool for database operations
  private final Pool pool;

  /**
   * Constructor for UserSQLDB.
   *
   * @param pool the connection pool to use for database operations
   * @throws NullPointerException if the pool is null
   */
  public UserSQLDB(Pool pool) {
    Objects.requireNonNull(pool);
    this.pool = pool;
  }

  public Future<Void> create(User user) {
    if (user == null) {
      return Future.failedFuture("User must not be null");
    }

    return pool.preparedQuery("INSERT INTO users (id, email, password, first_name, last_name) VALUES (?, ?, ?, ?, ?)")
      .execute(Tuple.of(
        user.getId(),
        user.getEmail(),
        user.getPassword(),
        user.getFirstName(),
        user.getLastName())
      )
      .map(rowSet -> {
        if (rowSet.rowCount() == 0) {
          throw new RuntimeException("Failed to create user in the database");
        }
        return null; // Void return type
      });
  }

  @Override
  public Future<List<User>> getAll() {
    // TODO: Add implementation for retrieving all users from database
    return pool.preparedQuery(
    "SELECT id, email, password, first_name, last_name FROM users"
    )
    .execute() // Future<RowSet<...>>
    .map(rowSet -> {
      List<User> users = new ArrayList<>();
      for (Row row : rowSet) {
      users.add(mapRowToUser(row));
      }
    return users;
    });
  }

  @Override
  public Future<Optional<User>> find(UUID id) {
    if (id == null) {
      return Future.failedFuture(new IllegalArgumentException("ID cannot be null"));
    }

    return pool.preparedQuery("SELECT id, email, password, first_name, last_name FROM users WHERE id = ?")
      .execute(Tuple.of(id))
      .map(rowSet -> {
        var iterator = rowSet.iterator();

        if (!iterator.hasNext()) {
          return Optional.empty();
        }

        return Optional.of(
          mapRowToUser(iterator.next())
        );
      });
  }

  @Override
  public Future<Void> update(User user) {
    // TODO: Add implementation for user update in database
    String query = "UPDATE users SET email = ?, first_name = ?, last_name = ? WHERE id = ?";
    return pool
              .preparedQuery(query)
              .execute(
                Tuple.of(
                  user.getEmail(),
                  user.getFirstName(),
                  user.getLastName(),
                  user.getId()))
              .mapEmpty();
  }

  @Override
  public Future<Void> delete(UUID id) {
    // TODO: Add implementation for user deletion in database (by user ID)
    String query = "DELETE FROM users WHERE id = ?";
    return pool
               .preparedQuery(query)
               .execute(Tuple.of(id))
               .mapEmpty();
  }

  @Override
  public Future<Optional<User>> findByEmail(String email) {
    if (email == null) {
      return Future.failedFuture(new IllegalArgumentException("Email cannot be null"));
    }

    return pool.preparedQuery("SELECT id, email, password, first_name, last_name FROM users WHERE email = ?")
      .execute(Tuple.of(email))
      .map(rowSet -> {
        var iterator = rowSet.iterator();

        if (!iterator.hasNext()) {
          return Optional.empty();
        }

        return Optional.of(
          mapRowToUser(iterator.next())
        );
      });
  }

  private User mapRowToUser(Row row) {
    UUID id = row.getUUID("id");
    String email = row.getString("email");
    String password = row.getString("password");
    String firstName = row.getString("first_name");
    String lastName = row.getString("last_name");

    return new User(id, email, password, firstName, lastName);
  }
}
